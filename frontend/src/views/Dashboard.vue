<template>
  <v-row>
    <v-col cols="12">
      <h1 class="mb-4">Welcome, {{ auth.user?.firstName }}</h1>
      <v-alert type="info" variant="tonal" class="mb-4">
        Signed in as <strong>{{ auth.role }}</strong>
      </v-alert>
    </v-col>
    <v-col cols="12" md="4" v-for="card in cards" :key="card.title">
      <v-card link :to="card.to">
        <v-card-title>
          <v-icon :icon="card.icon" class="mr-2" />
          {{ card.title }}
        </v-card-title>
        <v-card-text>{{ card.text }}</v-card-text>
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
