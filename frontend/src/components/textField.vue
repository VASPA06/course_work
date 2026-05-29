<script setup lang="ts">
const props = defineProps({
  placeholder: {
    default: 'Введите текст...',
    type: String,
  },
})
const model = defineModel()
</script>

<template>
  <v-text-field
      v-model="model"
      class="compact-bold-field"
      density="compact"
      hide-details
      :placeholder="props.placeholder"
      variant="outlined"
  />
</template>

<style scoped>
.compact-bold-field :deep(input) {
  font-weight: 700 !important;
  color: #333 !important;
}
.compact-bold-field :deep(.v-field__outline) {
  --v-field-border-opacity: 1;
  color: #bdbdbd !important;
}
.compact-bold-field :deep(.v-field:hover .v-field__outline) {
  color: #9e9e9e !important;
}
.compact-bold-field :deep(.v-field--focused .v-field__outline) {
  color: #757575 !important;
}
.compact-bold-field :deep(input::placeholder) {
  color: #bdbdbd !important;
  font-weight: 400;
  opacity: 1;
}
</style>