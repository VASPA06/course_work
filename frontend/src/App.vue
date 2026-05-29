<template>
  <v-app>
    <v-app-bar>
      <v-app-bar-title>Система хищник-жертва</v-app-bar-title>
    </v-app-bar>

    <v-navigation-drawer class="clean-drawer" rail>
      <v-list class="pa-0">
        <v-btn icon="mdi-view-dashboard" rounded="0" :to="{name: 'index'}" variant="text" />
        <v-btn icon="mdi-chart-line" rounded="0" :to="chartRoute"  variant="text" />
      </v-list>
    </v-navigation-drawer>

    <v-main class="ma-0">
      <router-view />
    </v-main>

  </v-app>
</template>

<script lang="ts" setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const chartRoute = computed(() => {
  let id = route.params.id

  if (!id) {
    id = localStorage.getItem('lastExperimentId')
  }
  if (id) {
    return { name: 'simulation.plot', params: { id } }
  }


  return { name: 'index' }
})
</script>
<style>
.clean-drawer :deep(.v-navigation-drawer) {
  padding: 0 !important;
}
</style>
