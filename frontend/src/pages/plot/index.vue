<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/api'

const route = useRoute()
const experimentId = route.params.id

const experimentMeta = ref<any>(null)
const stats = ref<any[]>([])
const loading = ref(true)

async function fetchStats() {
  try {
    loading.value = true
    const metaResponse = await api.get(`/experiments/${experimentId}/metadata`)
    experimentMeta.value = metaResponse.data

    const statsResponse = await api.get(`/experiments/${experimentId}/stats`)
    stats.value = statsResponse.data
  } catch (e) {
    console.error('Ошибка загрузки статистики эволюции:', e)
  } finally {
    loading.value = false
  }
}

const chartWidth = 600
const chartHeight = 400
const padding = 50

const maxYValue = computed(() => {
  if (stats.value.length === 0) return 100
  const values = stats.value.flatMap(s => [
    s.avgLifespanPrey,
    s.avgLifespanPredator,
    s.preyEatenCount,
    s.grassEatenCount
  ])
  return Math.max(...values, 10)
})

function getX(index: number) {
  if (stats.value.length <= 1) return padding
  return padding + (index / (stats.value.length - 1)) * (chartWidth - 2 * padding)
}

function getY(value: number) {
  const scale = (chartHeight - 2 * padding) / maxYValue.value
  return chartHeight - padding - value * scale
}

// Функция для определения, нужно ли показывать метку
function shouldShowLabel(index: number): boolean {
  if (stats.value.length <= 15) return true
  if (stats.value.length <= 30) return index % 2 === 0
  return index % 3 === 0
}

const preyLifespanPoints = computed(() => {
  return stats.value.map((s, i) => `${getX(i)},${getY(s.avgLifespanPrey)}`).join(' ')
})

const predatorLifespanPoints = computed(() => {
  return stats.value.map((s, i) => `${getX(i)},${getY(s.avgLifespanPredator)}`).join(' ')
})

const preyEatenPoints = computed(() => {
  return stats.value.map((s, i) => `${getX(i)},${getY(s.preyEatenCount)}`).join(' ')
})

const grassEatenPoints = computed(() => {
  return stats.value.map((s, i) => `${getX(i)},${getY(s.grassEatenCount)}`).join(' ')
})

onMounted(() => {
  fetchStats()
})
</script>

<template>
  <v-container fluid v-if="!loading && experimentMeta">
    <v-row>
      <v-col cols="12">
        <v-toolbar border="b" color="white" flat class="rounded-lg">
          <v-btn icon :to="{ name: 'simulation', params: { id: experimentId } }" variant="text" class="mr-2">
            <v-icon>mdi-arrow-left</v-icon>
          </v-btn>
          <v-toolbar-title class="font-weight-bold">
            Эволюционные показатели: {{ experimentMeta.name }}
          </v-toolbar-title>
        </v-toolbar>
      </v-col>
    </v-row>

    <v-row class="mt-2">

      <v-col cols="12" md="5" lg="5">
        <v-card border class="rounded-xl pa-4 fill-height d-flex flex-column justify-space-between" flat>
          <v-card-title class="font-weight-bold px-2 py-1 text-subtitle-1">
            Кривые обучения популяции
          </v-card-title>

          <div class="d-flex flex-column align-start px-2 mb-4">
            <span class="d-flex align-center mb-1 text-caption text-orange-darken-2 font-weight-bold">
              <v-icon size="14" class="mr-1">mdi-vector-line</v-icon> Ср. жизнь жертв (шаги)
            </span>
            <span class="d-flex align-center mb-1 text-caption text-red-darken-1 font-weight-bold">
              <v-icon size="14" class="mr-1">mdi-vector-line</v-icon> Ср. жизнь хищников (шаги)
            </span>
            <span class="d-flex align-center mb-1 text-caption text-purple-darken-1 font-weight-bold">
              <v-icon size="14" class="mr-1">mdi-vector-line</v-icon> Съедено жертв
            </span>
            <span class="d-flex align-center text-caption text-green-darken-1 font-weight-bold">
              <v-icon size="14" class="mr-1">mdi-vector-line</v-icon> Съедено травы
            </span>
          </div>

          <div class="chart-container d-flex justify-center">
            <svg :viewBox="`0 0 ${chartWidth} ${chartHeight}`" class="population-svg-chart">

              <line :x1="padding" :y1="chartHeight - padding" :x2="chartWidth - padding" :y2="chartHeight - padding" stroke="#999" stroke-width="2" />
              <line :x1="padding" :y1="padding" :x2="padding" :y2="chartHeight - padding" stroke="#999" stroke-width="2" />

              <text :x="padding - 10" :y="getY(0) + 5" text-anchor="end" class="chart-text">0</text>
              <text :x="padding - 10" :y="getY(maxYValue * 0.5) + 5" text-anchor="end" class="chart-text">{{ Math.round(maxYValue * 0.5) }}</text>
              <text :x="padding - 10" :y="getY(maxYValue) + 5" text-anchor="end" class="chart-text">{{ Math.round(maxYValue) }}</text>


              <g v-for="(s, i) in stats" :key="s.generationNumber">
                <template v-if="shouldShowLabel(i)">
                  <text
                      :x="getX(i)"
                      :y="chartHeight - padding + 20"
                      text-anchor="start"
                      transform="rotate(-30, getX(i), chartHeight - padding + 20)"
                      class="chart-text"
                  >
                    {{ s.generationNumber }}
                  </text>
                  <!-- Рисуем отметку на оси -->
                  <line
                      :x1="getX(i)"
                      :y1="chartHeight - padding - 5"
                      :x2="getX(i)"
                      :y2="chartHeight - padding + 5"
                      stroke="#999"
                      stroke-width="1.5"
                  />
                </template>
              </g>


              <polyline v-if="stats.length > 0" :points="preyLifespanPoints" fill="none" stroke="#fb8c00" stroke-width="3" stroke-linecap="round" />
              <polyline v-if="stats.length > 0" :points="predatorLifespanPoints" fill="none" stroke="#e53935" stroke-width="3" stroke-linecap="round" />
              <polyline v-if="stats.length > 0" :points="preyEatenPoints" fill="none" stroke="#8e24aa" stroke-width="3" stroke-linecap="round" />
              <polyline v-if="stats.length > 0" :points="grassEatenPoints" fill="none" stroke="#43a047" stroke-width="3" stroke-linecap="round" />
            </svg>
          </div>
        </v-card>
      </v-col>

      <v-col cols="12" md="7" lg="7">
        <v-card border class="rounded-xl fill-height d-flex flex-column" flat>
          <v-card-title class="font-weight-bold px-6 py-4">Таблица результатов</v-card-title>
          <v-divider />

          <div style="height: 500px; overflow-y: auto;">
            <v-table density="comfortable" class="text-start" fixed-header>
              <thead>
              <tr class="bg-grey-lighten-4">
                <th class="font-weight-bold text-subtitle-2 px-6 text-center" style="width: 80px; position: sticky; top: 0; background: #f5f5f5;">Поколение</th>
                <th class="font-weight-bold text-subtitle-2 text-orange-darken-2" style="position: sticky; top: 0; background: #f5f5f5;">Ср. жизнь жертв</th>
                <th class="font-weight-bold text-subtitle-2 text-red-darken-1" style="position: sticky; top: 0; background: #f5f5f5;">Ср. жизнь хищников</th>
                <th class="font-weight-bold text-subtitle-2 text-purple-darken-1" style="position: sticky; top: 0; background: #f5f5f5;">Убито жертв</th>
                <th class="font-weight-bold text-subtitle-2 text-green-darken-1" style="position: sticky; top: 0; background: #f5f5f5;">Съедено травы</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="row in stats" :key="row.generationNumber">
                <td class="px-6 font-weight-bold text-center text-subtitle-1">{{ row.generationNumber }}</td>
                <td class="text-orange-darken-2 font-weight-bold">{{ row.avgLifespanPrey.toFixed(1) }}</td>
                <td class="text-red-darken-1 font-weight-bold">{{ row.avgLifespanPredator.toFixed(1) }}</td>
                <td class="text-purple-darken-1 font-weight-bold">{{ row.preyEatenCount }}</td>
                <td class="text-green-darken-1 font-weight-bold">{{ row.grassEatenCount }}</td>
              </tr>
              </tbody>
            </v-table>
          </div>
        </v-card>
      </v-col>

    </v-row>
  </v-container>

  <v-container v-else class="fill-height d-flex justify-center align-center">
    <v-progress-circular indeterminate color="primary" size="64"></v-progress-circular>
  </v-container>
</template>

<style scoped>
.chart-container {
  width: 100%;
  max-width: 550px;
  margin: 0 auto;
}

.population-svg-chart {
  width: 100%;
  height: auto;
  display: block;
}

.chart-text {
  font-size: 10px;
  fill: #555555;
  font-family: Roboto, sans-serif;
}
</style>