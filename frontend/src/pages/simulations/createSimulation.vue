<script setup lang="ts">
import { ref } from 'vue'
import api from '../../api.ts'
import TextField from '../../components/textField.vue'
import { useRouter } from 'vue-router'
const router = useRouter()
const items = ref([
  { key: 'name', placeholder: 'Введите имя симуляции...', value: 'Моя симуляция' },
  { key: 'gridWidth', placeholder: 'Введите ширину сетки...', value: '40' },
  { key: 'gridHeight', placeholder: 'Введите высоту сетки...', value: '20' },
  { key: 'quantityPredators', placeholder: 'Введите количество хищников...', value: '5' },
  { key: 'quantityPreys', placeholder: 'Введите количество жертв...', value: '15' },
  { key: 'speed', placeholder: 'Введите скорость агентов...', value: '1' },
  { key: 'lifeTime', placeholder: 'Введите продолжительность жизни...', value: '100' },
  { key: 'quantityFood', placeholder: 'Введите количество еды...', value: '50' },
  { key: 'radiusVision', placeholder: 'Введите радиус зрения агентов...', value: '4' },
  { key: 'hungerAgents', placeholder: 'Введите голод агентов...', value: '20' },
  { key: 'seed', placeholder: 'Введите сид генерации...', value: '42' },
  { key: 'maxIterations', placeholder: 'Количество итераций внутри поколения...', value: '54' },
  { key: 'totalGenerations', placeholder: 'Количество поколений ...', value: '10' },
])

const itemsEntityType = ref([
  { key: 'entity_code', placeholder: 'Код хищника (1)...', value: '1' },
  { key: 'entity_code', placeholder: 'Код жертвы (2)...', value: '2' },
  { key: 'entity_code', placeholder: 'Код еды (3)...', value: '3' },
])
const namesEntity = ['Хищник', 'Жертва', 'Еда']
const loading = ref(false)
const isDialogOpen = ref(false)

async function sendData () {
  if (loading.value) return

  loading.value = true

  const payload = items.value.reduce((acc, item) => {
    const val = item.key === 'name' ? item.value : Number(item.value)
    acc[item.key] = val
    return acc
  }, {} as any)

  payload.predatorCode = Number(itemsEntityType.value[0].value)
  payload.preyCode = Number(itemsEntityType.value[1].value)
  payload.foodCode = Number(itemsEntityType.value[2].value)

  const maxIterations = payload.maxIterations || 54
  const totalGenerations = payload.totalGenerations || 10
  try {
    const response = await api.post(`/simulation/start?maxIterations=${maxIterations}&totalGenerations=${totalGenerations}`, payload)


    const warning = response.data.warningMessage
    if (warning) {
      alert(warning)
    }

    isDialogOpen.value = false
    router.push({ name: 'index' })
  }
  catch (error) {
    console.error('Ошибка при создании симуляции:', error)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <v-row class="pa-2">
    <v-col
        v-for="(item, index) in items"
        :key="index"
        cols="6"
    >
      <div class="text-caption mb-1 text-grey-darken-1 font-weight-medium" style="text-transform: capitalize;">
        {{ item.key }}
      </div>
      <TextField
          v-model="item.value"
          :placeholder="item.placeholder"
      />
    </v-col>

    <v-col cols="12" class="text-end">
      <v-btn class="bg-blue rounded-xl px-6" :loading="loading" @click="isDialogOpen = true"> Продолжить </v-btn>
    </v-col>

    <v-dialog v-model="isDialogOpen" max-width="500">
      <v-card class="pa-4 rounded-xl">
        <v-card-title class="font-weight-bold">Коды сущностей</v-card-title>
        <v-card-text>
          <v-row v-for="(item, index) in itemsEntityType" :key="index" class="mb-2">
            <v-col cols="12">
              <div class="text-caption mb-1 font-weight-bold">{{ namesEntity[index] }}</div>
              <TextField v-model="item.value" :placeholder="item.placeholder" />
            </v-col>
          </v-row>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn color="grey-darken-1" variant="text" class="rounded-xl" @click="isDialogOpen = false">Отмена</v-btn>
          <v-btn class="bg-blue rounded-xl px-6" :loading="loading" @click="sendData"> Создать симуляцию </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </v-row>
</template>