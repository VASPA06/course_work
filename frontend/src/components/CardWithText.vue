<template>
  <v-card border class="rounded-xl w-100" flat>
    <v-card-item class="py-2">
      <div class="d-flex align-center">
        <div class="flex-grow-1 text-start">
          <v-text-field
            v-if="isEditing"
            v-model="title"
            autofocus
            class="title-input"
            density="compact"
            hide-details
            variant="underlined"
            @blur="isEditing = false"
            @keyup.enter="isEditing = false"
          />

          <h3
            v-else
            class="text-h6 cursor-pointer text-truncate"
            @click="isEditing = true"
          >
            {{ title }}
          </h3>
        </div>

        <v-btn
          color="grey-darken-1"
          :icon="showDetails ? 'mdi-chevron-up' : 'mdi-chevron-down'"
          variant="text"
          @click="showDetails = !showDetails"
        />

        <v-btn
          color="green"
          icon="mdi-play"
          :to="{ name: 'simulation' }"
          variant="text"
        />

        <v-btn
          color="red-accent-4"
          icon="mdi-delete-outline"
          variant="text"
          @click="deleteCard"
        />
      </div>
    </v-card-item>

    <v-expand-transition>
      <div v-show="showDetails">
        <v-divider />

        <v-table class="parameters-table" density="compact">
          <thead>
            <tr>
              <th class="text-left">Параметр</th>
              <th class="text-left">Значение</th>
            </tr>
          </thead>

          <tbody>
            <tr v-for="item in parameters" :key="item.name">
              <td class="text-grey-darken-1">{{ item.name }}</td>
              <td class="font-weight-bold">{{ item.value }}</td>
            </tr>
          </tbody>
        </v-table>
      </div>
    </v-expand-transition>

  </v-card>
</template>

<script setup>
  import { ref } from 'vue'

  const title = ref('Симуляция #1')
  const isEditing = ref(false)
  const showDetails = ref(false)

  const parameters = ref([
    { name: 'Рождаемость жертв', value: '0.8' },
    { name: 'Смертность хищников', value: '0.2' },
    { name: 'Эффективность охоты', value: '0.01' },
    { name: 'Нач. популяция', value: '500' },
  ])

  function deleteCard () {
    console.log('Удаление карточки...')
  }
</script>

<style scoped>
.parameters-table {
  background: transparent !important;
}

.cursor-pointer {
  cursor: pointer;
}

.cursor-pointer:hover {
  text-decoration: underline;
  color: #1867c0;
}

.title-input :deep(input) {
  padding-top: 0;
  padding-bottom: 0;
  min-height: auto;
  font-size: 1.25rem;
  font-weight: 500;
}
</style>
