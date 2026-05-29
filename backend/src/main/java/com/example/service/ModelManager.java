package com.example.service;

import com.example.entity.*;
import com.example.repository.GenomeRepository;
import com.model.agents.Agent;
import com.model.agents.Predator;
import com.model.agents.Prey;
import com.model.grid.Entity;
import com.model.grid.Grid;
import com.model.matrix.Matrix;
import com.model.ml.neuron_network.MLP.MLP;
import jakarta.transaction.Transactional;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Getter
@Setter
@Service
public class ModelManager {

    private ExperimentService experimentService;
    private EntityCoordinateService entityCoordinateService;
    private GenomeService genomeService;
    private GenerationService generationService;
    private IterationService iterationService;
    private GenomeRepository genomeRepository;

    private Grid grid;
    private List<Agent> activeAgents = new ArrayList<>();

    // Уникальный токен активного фонового потока симуляции для предотвращения Race Condition
    private volatile String activeRunToken = null;
    private volatile boolean wasPreviousAborted = false;

    // Карта безопасности в памяти для надежной фиксации геномов агентов
    private Map<Agent, Long> agentGenomeMap = new HashMap<>();
    private Map<Agent, Long> allGenomesMap = new HashMap<>();
    private Map<Agent, Integer> agentFitnessMap = new HashMap<>();

    // Карта для фиксации последней физической координаты каждого генома (нужна для сохранения ID родителей)
    private Map<Long, EntityCoordinateEntity> genomeLastCoordinateMap = new HashMap<>();

    // Переменные сбора статистики
    private int currentPreyEatenCount = 0;
    private int currentGrassEatenCount = 0;
    private int currentDiedOfOldAgeCount = 0;

    private GenerationEntity currentGeneration;
    private IterationEntity lastIteration;
    private int iterationCount = 1;

    // Конструктор со всеми зависимостями
    public ModelManager(ExperimentService experimentService,
                        EntityCoordinateService entityCoordinateService,
                        GenomeService genomeService,
                        GenerationService generationService,
                        IterationService iterationService,
                        GenomeRepository genomeRepository) {
        this.experimentService = experimentService;
        this.entityCoordinateService = entityCoordinateService;
        this.genomeService = genomeService;
        this.generationService = generationService;
        this.iterationService = iterationService;
        this.genomeRepository = genomeRepository;
    }

    public ExperimentEntity startExperiment(ExperimentRequest request, Integer maxCountIterations, Integer totalGenerations) {
        log.info("Инициализация эксперимента: {}", request.name());
        if (activeRunToken != null) {
            log.warn("Обнаружена активная фоновая симуляция. Будет произведена принудительная остановка.");
            wasPreviousAborted = true;
        } else {
            wasPreviousAborted = false;
        }


        String myToken = UUID.randomUUID().toString();
        activeRunToken = myToken;
        ExperimentEntity experiment = experimentService.setupFullExperiment(request);

        CompletableFuture.runAsync(() -> {
            try {
                log.info("Фоновый поток [{}]: успешно запущен для эксперимента ID: {}", myToken, experiment.getId());

                int width = experiment.getGridWidth() != null ? experiment.getGridWidth() : 30;
                int height = experiment.getGridHeight() != null ? experiment.getGridHeight() : 20;
                int maxSteps = maxCountIterations != null ? maxCountIterations : 50;
                int gensCount = totalGenerations != null ? totalGenerations : 10;

                // Присваиваем значение свойству класса, чтобы stepSimulation() его видел
                currentGeneration = generationService.createGeneration(experiment.getId(), maxSteps);


                for (int g = 1; g <= gensCount; g++) {

                    if (!myToken.equals(activeRunToken)) {
                        log.info("Фоновый поток [{}]: Обнаружен запуск нового эксперимента. Предыдущий поток остановлен.", myToken);
                        return;
                    }

                    log.info("=== СТАРТ ПОКОЛЕНИЯ {} из {} (Поток: {}) ===", g, gensCount, myToken);


                    grid = new Grid(width, height);
                    activeAgents.clear();
                    agentGenomeMap.clear();
                    allGenomesMap.clear();
                    agentFitnessMap.clear();
                    genomeLastCoordinateMap.clear();
                    iterationCount = 1;

                    currentPreyEatenCount = 0;
                    currentGrassEatenCount = 0;
                    currentDiedOfOldAgeCount = 0;


                    lastIteration = iterationService.createIteration(currentGeneration, iterationCount);
                    addAgentsInGrid(experiment, maxSteps, currentGeneration, lastIteration);

                    for (int i = 1; i < maxSteps; i++) {

                        if (!myToken.equals(activeRunToken)) {
                            log.info("Фоновый поток [{}]: Остановка на шаге {}/{}", myToken, i, maxSteps);
                            return;
                        }
                        stepSimulation();
                        Thread.sleep(10);
                    }

                    log.info("=== ЗАВЕРШЕНИЕ ПОКОЛЕНИЯ {} ===", g);

                    double preyLifespanSum = 0;
                    int preyCount = 0;
                    double predatorLifespanSum = 0;
                    int predatorCount = 0;

                    for (Map.Entry<Agent, Integer> entry : agentFitnessMap.entrySet()) {
                        Agent agent = entry.getKey();
                        int lifespan = entry.getValue();
                        if (agent instanceof Prey) {
                            preyLifespanSum += lifespan;
                            preyCount++;
                        } else if (agent instanceof Predator) {
                            predatorLifespanSum += lifespan;
                            predatorCount++;
                        }
                    }

                    double avgPreyLifespan = preyCount > 0 ? preyLifespanSum / preyCount : 0.0;
                    double avgPredatorLifespan = predatorCount > 0 ? predatorLifespanSum / predatorCount : 0.0;

                    currentGeneration.setAvgLifespanPrey(avgPreyLifespan);
                    currentGeneration.setAvgLifespanPredator(avgPredatorLifespan);
                    currentGeneration.setPreyEatenCount(currentPreyEatenCount);
                    currentGeneration.setGrassEatenCount(currentGrassEatenCount);
                    currentGeneration.setDiedOfOldAgeCount(currentDiedOfOldAgeCount);

                    generationService.save(currentGeneration);

                    if (g < gensCount) {
                        if (!myToken.equals(activeRunToken)) return;
                        currentGeneration = runGeneticAlgorithm(experiment, currentGeneration);
                    }
                }

                log.info("Фоновый поток [{}]: все {} поколений симуляции успешно рассчитаны!", myToken, gensCount);
            } catch (Exception e) {
                log.error("Ошибка в фоновом потоке симуляции: ", e);
            } finally {

                if (myToken.equals(activeRunToken)) {
                    activeRunToken = null;
                    wasPreviousAborted = false;
                    cleanup();
                }
            }
        });

        return experiment;
    }

    @Transactional
    public GenerationEntity runGeneticAlgorithm(ExperimentEntity experiment, GenerationEntity completedGeneration) {
        log.info("Запуск генетического отбора для поколения ID: {}", completedGeneration.getId());

        GenerationEntity nextGeneration = generationService.createGeneration(
                experiment.getId(),
                completedGeneration.getMaxQuantityIterations()
        );

        Map<EntityTypeEntity, List<GenomeFitness>> populations = new HashMap<>();

        for (Map.Entry<Agent, Long> entry : allGenomesMap.entrySet()) {
            Agent agent = entry.getKey();
            Long genomeId = entry.getValue();

            GenomeEntity genome = genomeService.findById(genomeId);
            EntityTypeEntity type = genome.getEntityType();
            int fitness = agentFitnessMap.getOrDefault(agent, 1);

            populations.computeIfAbsent(type, k -> new ArrayList<>())
                    .add(new GenomeFitness(genome, fitness));
        }

        Random random = new Random();
        int[] topology = {16, 16, 4};
        Matrix templateInput = Matrix.zeros(8, 1);

        for (Map.Entry<EntityTypeEntity, List<GenomeFitness>> popEntry : populations.entrySet()) {
            EntityTypeEntity type = popEntry.getKey();
            List<GenomeFitness> members = popEntry.getValue();

            members.sort((m1, m2) -> Integer.compare(m2.getFitness(), m1.getFitness()));
            int targetPopulationSize = members.size();

            int parentPoolSize = Math.min(50, targetPopulationSize);
            List<GenomeFitness> parentPool = new ArrayList<>(members.subList(0, parentPoolSize));
            Collections.shuffle(parentPool, random);

            int childrenCreated = 0;
            int pairIndex = 0;

            while (childrenCreated < targetPopulationSize) {
                GenomeEntity parent1 = parentPool.get(pairIndex % parentPoolSize).getGenome();
                GenomeEntity parent2 = parentPool.get((pairIndex + 1) % parentPoolSize).getGenome();
                pairIndex += 2;

                EntityCoordinateEntity parent1Coord = genomeLastCoordinateMap.get(parent1.getId());
                EntityCoordinateEntity parent2Coord = genomeLastCoordinateMap.get(parent2.getId());

                MLP child1Brain = new MLP(templateInput, topology);
                MLP parent2BrainA = new MLP(templateInput, topology);

                child1Brain.deserializeWeights(parent1.getWeights());
                parent2BrainA.deserializeWeights(parent2.getWeights());

                double alpha1 = random.nextDouble();
                child1Brain.crossoverAndMutate(parent2BrainA, alpha1, 0.1);

                byte[] child1Weights = child1Brain.serializeWeights();
                GenomeEntity child1Genome = genomeService.createInitialGenome(type, nextGeneration, child1Weights);

                child1Genome.setEntity1(parent1Coord);
                child1Genome.setEntity2(parent2Coord);
                child1Genome.setExperiment(experiment);
                genomeRepository.saveAndFlush(child1Genome);

                childrenCreated++;


                if (childrenCreated < targetPopulationSize) {
                    MLP child2Brain = new MLP(templateInput, topology);
                    MLP parent2BrainB = new MLP(templateInput, topology);

                    child2Brain.deserializeWeights(parent1.getWeights());
                    parent2BrainB.deserializeWeights(parent2.getWeights());

                    double alpha2 = random.nextDouble();
                    child2Brain.crossoverAndMutate(parent2BrainB, alpha2, 0.1);

                    byte[] child2Weights = child2Brain.serializeWeights();
                    GenomeEntity child2Genome = genomeService.createInitialGenome(type, nextGeneration, child2Weights);


                    child2Genome.setEntity1(parent1Coord);
                    child2Genome.setEntity2(parent2Coord);
                    child2Genome.setExperiment(experiment);
                    genomeRepository.saveAndFlush(child2Genome);

                    childrenCreated++;
                }
            }
        }

        log.info("Генетическая эволюция поколения ID: {} завершена. Создано поколение ID: {}.", completedGeneration.getId(), nextGeneration.getId());

        return nextGeneration;
    }

    private void addAgentsInGrid(ExperimentEntity experimentEntity, Integer maxCountIterations, GenerationEntity generation, IterationEntity iteration) {
        Set<EntityTypeEntity> entityTypeSet = experimentService.getEntityTypes(experimentEntity.getId());
        long seedValue = experimentEntity.getSeed() != null ? experimentEntity.getSeed().longValue() : 42L;
        Random random = new Random(seedValue);
        Map<String, Double> config = new HashMap<>();
        config.put("lifetime_agents", experimentEntity.getLifetimeAgents() != null ? experimentEntity.getLifetimeAgents().doubleValue() : 100.0);
        config.put("hunger_agents", experimentEntity.getHungerAgents() != null ? experimentEntity.getHungerAgents().doubleValue() : 20.0);
        config.put("speed_agents", experimentEntity.getSpeedAgents() != null ? experimentEntity.getSpeedAgents().doubleValue() : 1.0);
        config.put("radius_vision_agents", experimentEntity.getRadiusVisionAgents() != null ? experimentEntity.getRadiusVisionAgents().doubleValue() : 4.0);

        List<GenomeEntity> evolvedGenomes = genomeService.findGenomesByGenerationId(generation.getId());

        Map<EntityTypeEntity, Queue<GenomeEntity>> evolvedGenomesPool = new HashMap<>();
        if (evolvedGenomes != null && !evolvedGenomes.isEmpty()) {
            for (GenomeEntity g : evolvedGenomes) {
                evolvedGenomesPool.computeIfAbsent(g.getEntityType(), k -> new LinkedList<>()).add(g);
            }
        }

        int predatorCode = entityTypeSet.stream().filter(t -> t.getName().equals("Хищник")).map(EntityTypeEntity::getEntityCode).findFirst().orElse(-1);
        int preyCode = entityTypeSet.stream().filter(t -> t.getName().equals("Жертва")).map(EntityTypeEntity::getEntityCode).findFirst().orElse(-1);
        int foodCode = entityTypeSet.stream().filter(t -> t.getName().equals("Еда")).map(EntityTypeEntity::getEntityCode).findFirst().orElse(-1);

        for (EntityTypeEntity entityType : entityTypeSet) {
            int count = 0;
            if (entityType.getName().equals("Хищник")) {
                count = experimentEntity.getQuantityPredators() != null ? experimentEntity.getQuantityPredators() : 0;
            } else if (entityType.getName().equals("Жертва")) {
                count = experimentEntity.getQuantityPreys() != null ? experimentEntity.getQuantityPreys() : 0;
            } else if (entityType.getName().equals("Еда")) {
                count = experimentEntity.getQuantityFood() != null ? experimentEntity.getQuantityFood() : 0;
            }

            Queue<GenomeEntity> evolvedPool = evolvedGenomesPool.get(entityType);

            for (int i = 0; i < count; i++) {
                int x = random.nextInt(grid.getWidth());
                int y = random.nextInt(grid.getHeight());
                if (entityType.getName().equals("Хищник") || entityType.getName().equals("Жертва")) {
                    Matrix templateInput = Matrix.zeros(8, 1);
                    int[] topology = {16, 16, 4};
                    MLP brain = new MLP(templateInput, topology);
                    Agent agent;
                    if (entityType.getName().equals("Хищник")) {
                        agent = new Predator(entityType.getEntityCode(), brain, config, (int)(seedValue + i), preyCode);
                    } else {
                        agent = new Prey(entityType.getEntityCode(), brain, (int)(seedValue + i), config, foodCode);
                    }
                    agent.setCoordinates(x, y);
                    agent.setGrid(grid);

                    GenomeEntity genome;

                    if (evolvedPool != null && !evolvedPool.isEmpty()) {
                        genome = evolvedPool.poll();
                        brain.deserializeWeights(genome.getWeights());
                    } else {
                        genome = genomeService.createInitialGenome(entityType, generation, brain.serializeWeights());

                        genome.setExperiment(experimentEntity);
                        genomeRepository.saveAndFlush(genome);
                    }

                    agent.setGenomeId(genome.getId());

                    grid.addEntity(agent);
                    activeAgents.add(agent);

                    agentGenomeMap.put(agent, genome.getId());
                    allGenomesMap.put(agent, genome.getId());
                    agentFitnessMap.put(agent, 1);

                    EntityCoordinateEntity coord = entityCoordinateService.updateEntityCoordinate(new EntityCoordinateRequest(null, genome.getId(), x, y, iteration.getId()));

                    genomeLastCoordinateMap.put(genome.getId(), coord);
                } else {
                    Entity food = new Entity(entityType.getEntityCode());
                    food.setCoordinates(x, y);
                    grid.addEntity(food);
                    entityCoordinateService.updateEntityCoordinate(new EntityCoordinateRequest(null, null, x, y, iteration.getId()));
                }
            }
        }
    }

    @Transactional
    public Set<EntityCoordinateEntity> stepSimulation() {
        iterationCount++;
        lastIteration = iterationService.createIteration(currentGeneration, iterationCount);
        Set<EntityCoordinateEntity> updatedCoordinates = new HashSet<>();
        Iterator<Agent> iterator = activeAgents.iterator();
        while (iterator.hasNext()) {
            Agent agent = iterator.next();

            if (!grid.getEntitiesAt(agent.getX(), agent.getY()).contains(agent)) {
                if (agent instanceof Prey) {
                    currentPreyEatenCount++;
                }
                iterator.remove();
                agentGenomeMap.remove(agent);
                continue;
            }

            grid.removeEntity(agent);
            agent.move();

            int wrappedX = (agent.getX() + grid.getWidth()) % grid.getWidth();
            int wrappedY = (agent.getY() + grid.getHeight()) % grid.getHeight();
            agent.setCoordinates(wrappedX, wrappedY);

            grid.addEntity(agent);

            int foodBefore = (int) grid.getEntitiesInGrid().stream().filter(e -> !(e instanceof Agent)).count();
            agent.eat();
            int foodAfter = (int) grid.getEntitiesInGrid().stream().filter(e -> !(e instanceof Agent)).count();
            if (foodAfter < foodBefore) {
                currentGrassEatenCount++;
            }

            agentFitnessMap.put(agent, agentFitnessMap.getOrDefault(agent, 1) + 1);

            double lifetime = agent.getParam("lifetime_agents");
            double hunger = agent.getParam("hunger_agents");

            if (lifetime > 0.0 && lifetime <= 1.0) {
                currentDiedOfOldAgeCount++;
                agent.dead();
            } else if (hunger > 0.0 && hunger <= 1.0) {
                agent.dead();
            } else {
                double speed = agent.getParam("speed_agents") != null ? agent.getParam("speed_agents") : 1.0;
                agent.updateParam("lifetime_agents", -1.0);
                agent.updateParam("hunger_agents", -1.0 * speed);
            }

            if (grid.getEntitiesAt(agent.getX(), agent.getY()).contains(agent)) {
                Long genomeId = agentGenomeMap.get(agent);
                EntityCoordinateEntity coord = entityCoordinateService.updateEntityCoordinate(
                        new EntityCoordinateRequest(null, genomeId, agent.getX(), agent.getY(), lastIteration.getId())
                );
                updatedCoordinates.add(coord);

                genomeLastCoordinateMap.put(genomeId, coord);
            }
        }

        List<Entity> allEntities = grid.getEntitiesInGrid();
        for (Entity entity : allEntities) {
            if (!(entity instanceof Agent)) {
                EntityCoordinateEntity coord = entityCoordinateService.updateEntityCoordinate(
                        new EntityCoordinateRequest(null, null, entity.getX(), entity.getY(), lastIteration.getId())
                );
                updatedCoordinates.add(coord);
            }
        }

        return updatedCoordinates;
    }

    private void cleanup() {
        log.info("Фоновый поток: запуск принудительной очистки оперативной памяти...");
        activeAgents.clear();
        agentGenomeMap.clear();
        allGenomesMap.clear();
        agentFitnessMap.clear();
        genomeLastCoordinateMap.clear();

        grid = null;
        currentGeneration = null;
        lastIteration = null;
        iterationCount = 1;
        log.info("Оперативная память бэкенда успешно очищена.");
    }
}