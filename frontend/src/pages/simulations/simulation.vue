<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/api'
import Grid from '@/components/simulation/grid.vue'

const route = useRoute()
const experimentId = route.params.id

const experimentMeta = ref<any>(null)

const currentStep = ref(1)
const totalSteps = ref(1)

const currentGeneration = ref(1)
const totalGenerations = ref(1)

const entities = ref([])
const loading = ref(true)

const isPlaying = ref(false)
const playbackSpeed = ref(500)
const intervalId = ref<any>(null)


async function fetchMetadata() {
  try {
    loading.value = true
    const response = await api.get(`/experiments/${experimentId}/metadata`)
    experimentMeta.value = response.data
    totalSteps.value = response.data.totalSteps
    totalGenerations.value = response.data.totalGenerations || 1 // Получаем число поколений с бэкенда


    await fetchStepCoordinates(currentStep.value, currentGeneration.value)
  } catch (e) {
    console.error('Не удалось загрузить метаданные эксперимента', e)
  } finally {
    loading.value = false
  }
}


async function fetchStepCoordinates(step: number, generation: number) {
  try {
    const response = await api.get(`/experiments/${experimentId}/steps/${step}/coordinates?generationNumber=${generation}`)
    entities.value = response.data
  } catch (e) {
    console.error(`Не удалось загрузить координаты для поколения ${generation}, шага ${step}`, e)
  }
}

function togglePlay() {
  if (isPlaying.value) {
    stopPlayback()
  } else {
    startPlayback()
  }
}

function startPlayback() {
  isPlaying.value = true
  intervalId.value = setInterval(async () => {
    if (currentStep.value < totalSteps.value) {
      currentStep.value++
      await fetchStepCoordinates(currentStep.value, currentGeneration.value)
    } else {
      stopPlayback()
    }
  }, playbackSpeed.value)
}

function stopPlayback() {
  isPlaying.value = false
  if (intervalId.value) {
    clearInterval(intervalId.value)
    intervalId.value = null
  }
}

async function nextStep() {
  if (currentStep.value < totalSteps.value) {
    currentStep.value++
    await fetchStepCoordinates(currentStep.value, currentGeneration.value)
  }
}

async function prevStep() {
  if (currentStep.value > 1) {
    currentStep.value--
    await fetchStepCoordinates(currentStep.value, currentGeneration.value)
  }
}

async function nextGeneration() {
  if (currentGeneration.value < totalGenerations.value) {
    stopPlayback() // Всегда останавливаем плеер при смене поколений
    currentGeneration.value++
    currentStep.value = 1 // Сбрасываем шаг на первый
    await fetchStepCoordinates(currentStep.value, currentGeneration.value)
  }
}

async function prevGeneration() {
  if (currentGeneration.value > 1) {
    stopPlayback()
    currentGeneration.value--
    currentStep.value = 1
    await fetchStepCoordinates(currentStep.value, currentGeneration.value)
  }
}

onMounted(() => {
  localStorage.setItem('lastExperimentId', experimentId.toString())
  fetchMetadata()
})

onUnmounted(() => {
  stopPlayback()
})
</script>

<template>
  <v-container fluid v-if="!loading && experimentMeta">
    <v-row>
      <v-col cols="12">
        <v-toolbar border="b" color="white" flat class="rounded-lg">
          <v-toolbar-title class="font-weight-bold text-subtitle-1">
            {{ experimentMeta.name }}
          </v-toolbar-title>

          <v-divider class="mx-4" vertical></v-divider>

          <v-btn icon @click="prevGeneration" :disabled="currentGeneration <= 1 || isPlaying">
            <v-icon>mdi-arrow-left-bold-circle-outline</v-icon>
          </v-btn>

          <span class="text-subtitle-1 mx-2 font-weight-medium">
            Поколение: {{ currentGeneration }} / {{ totalGenerations }}
          </span>

          <v-btn icon @click="nextGeneration" :disabled="currentGeneration >= totalGenerations || isPlaying">
            <v-icon>mdi-arrow-right-bold-circle-outline</v-icon>
          </v-btn>

          <v-divider class="mx-4" vertical></v-divider>

          <!-- Навигация по Шагам внутри выбранного поколения -->
          <v-btn icon @click="prevStep" :disabled="currentStep <= 1 || isPlaying">
            <v-icon>mdi-skip-previous</v-icon>
          </v-btn>

          <v-btn :color="isPlaying ? 'red' : 'green'" icon @click="togglePlay" class="mx-2">
            <v-icon>{{ isPlaying ? 'mdi-pause' : 'mdi-play' }}</v-icon>
          </v-btn>

          <v-btn icon @click="nextStep" :disabled="currentStep >= totalSteps || isPlaying">
            <v-icon>mdi-skip-next</v-icon>
          </v-btn>

          <span class="text-subtitle-1 mx-2 font-weight-medium">
            Шаг: {{ currentStep }} / {{ totalSteps }}
          </span>

          <v-spacer></v-spacer>

          <v-btn color="blue" icon :to="{name: 'simulation.plot'}" variant="text">
            <v-icon>mdi-chart-line</v-icon>
          </v-btn>
        </v-toolbar>
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="12" class="d-flex justify-center">
        <Grid
            :cols="experimentMeta.gridWidth"
            :rows="experimentMeta.gridHeight"
            :cell-size="20"
            :entities="entities"
        />
      </v-col>
    </v-row>
  </v-container>

  <v-container v-else class="fill-height d-flex justify-center align-center">
    <v-progress-circular indeterminate color="primary" size="64"></v-progress-circular>
  </v-container>
</template>