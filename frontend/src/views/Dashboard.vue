<template>
  <v-row>
    <v-col cols="12">
      <!-- TCU Banner -->
      <v-card color="primary" rounded="xl" class="mb-6 pa-2" elevation="2">
        <v-card-text class="d-flex align-center">
          <v-icon icon="mdi-frog" size="48" color="white" class="mr-4" />
          <div>
            <div class="text-white text-h5 font-weight-bold">Welcome, {{ auth.user?.firstName }}!</div>
            <div class="text-white opacity-80 text-body-2">Texas Christian University · Horned Frogs Senior Design</div>
          </div>
          <v-spacer />
          <v-chip color="white" text-color="primary" variant="elevated" size="small">{{ auth.role }}</v-chip>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col cols="12" md="4" v-for="card in cards" :key="card.title">
      <v-card link :to="card.to" rounded="xl" hover elevation="1" class="tcu-dashboard-card">
        <v-card-text class="pa-5">
          <v-icon :icon="card.icon" color="primary" size="36" class="mb-3" />
          <div class="text-h6 font-weight-bold mb-1">{{ card.title }}</div>
          <div class="text-body-2 text-medium-emphasis">{{ card.text }}</div>
        </v-card-text>
        <div class="tcu-card-accent" />
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()

const cards = computed(() => {
  if (auth.isAdmin) {
    return [
      { title: 'Manage Users', to: '/users', icon: 'mdi-account-group', text: 'Invite, edit, and deactivate users.' },
      { title: 'Sections', to: '/sections', icon: 'mdi-school', text: 'Create senior design sections.' },
      { title: 'Rubrics', to: '/rubrics', icon: 'mdi-clipboard-list', text: 'Define evaluation rubrics.' }
    ]
  }
  if (auth.isInstructor) {
    return [
      { title: 'My Sections', to: '/sections', icon: 'mdi-school', text: 'View and manage your sections.' },
      { title: 'Teams', to: '/teams', icon: 'mdi-account-multiple', text: 'View teams you supervise.' },
      { title: 'Reports', to: '/reports', icon: 'mdi-chart-bar', text: 'Review submissions and scores.' }
    ]
  }
  return [
    { title: 'My Team', to: '/teams', icon: 'mdi-account-multiple', text: 'See your team members.' },
    { title: 'Submit WAR', to: '/wars', icon: 'mdi-file-document-edit', text: 'File your weekly activity report.' },
    { title: 'Peer Evaluations', to: '/evaluations', icon: 'mdi-star-check', text: 'Evaluate your teammates.' }
  ]
})
</script>

<style scoped>
.tcu-dashboard-card {
  border-left: 4px solid #4D1979;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.tcu-dashboard-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(77, 25, 121, 0.15) !important;
}
</style>
