<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import api from '@/api'

  const experiments = ref<any[]>([])
  const loading = ref(true)
  const error = ref<string | null>(null)

  async function fetchExperiments() {
    loading.value = true
    error.value = null
    try {
      console.log('Fetching experiments from:', api.defaults.baseURL + '/experiments')
      const response = await api.get('/experiments')
      console.log('Experiments received:', response.data)
      experiments.value = response.data
    } catch (e: any) {
      error.value = e.message || 'Ошибка при загрузке данных'
    } finally {
      loading.value = false
    }
  }

  onMounted(() => {
    fetchExperiments()
  })
</script>

<template>
  <v-container align="start" class="pa-2" fluid style="height: 100%; overflow-y: auto;">

    <div v-if="loading" class="d-flex justify-center pa-10">
      <v-progress-circular indeterminate color="primary"></v-progress-circular>
    </div>

    <v-alert v-else-if="error" type="error" class="mb-4">
      {{ error }}
      <v-btn size="small" variant="text" @click="fetchExperiments">Повторить</v-btn>
    </v-alert>

    <v-row v-else>
      <v-col v-if="experiments.length === 0" cols="12" class="text-center text-grey pa-10">
        Нет созданных симуляций
      </v-col>
      <v-col v-for="(exp, index) in experiments" :key="exp.id || index" class="pb-1" cols="12">
        <v-card border class="rounded-xl w-100" flat>
          <v-card-item class="py-2">
            <div class="d-flex align-center">
              <div class="flex-grow-1 text-start">
                <h3 class="text-h6">{{ exp.name || ('Симуляция #' + (exp.id || index)) }}</h3>
              </div>

              <v-btn
                  v-if="exp && exp.id"
                  color="green"
                  icon="mdi-play"
                  :to="{ name: 'simulation', params: { id: exp.id } }"
                  variant="text"
              />
            </div>
          </v-card-item>
        </v-card>
      </v-col>
    </v-row>

    <v-col class="text-end" cols="12">
      <v-btn class="bg-blue rounded-xl" :to="{name: 'simulation.create'}"> Создать симуляцию </v-btn>
    </v-col>
  </v-container>
</template>
