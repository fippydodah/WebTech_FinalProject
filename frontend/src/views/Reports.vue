<template>
  <v-card>
    <v-card-title>Reports</v-card-title>
    <v-card-text>
      <v-select v-model="teamId" :items="teams" item-title="name" item-value="id" label="Team" @update:modelValue="load" />
      <v-text-field v-model.number="week" label="Week (optional)" type="number" @blur="load" />

      <h3 class="mt-4">WAR Submissions</h3>
      <v-data-table :headers="warHeaders" :items="wars" />

      <h3 class="mt-4">Peer Evaluations</h3>
      <v-data-table :headers="evalHeaders" :items="evals" />
    </v-card-text>
  </v-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const teams = ref([])
const teamId = ref(null)
const week = ref(null)
const wars = ref([])
const evals = ref([])
const warHeaders = [
  { title: 'Student', key: 'name' },
  { title: 'WARs Submitted', key: 'warsSubmitted' },
  { title: 'Total Hours', key: 'totalHours' }
]
const evalHeaders = [
  { title: 'Student', key: 'name' },
  { title: 'Evaluations Received', key: 'evaluationsReceived' },
  { title: 'Average Score', key: 'averageScore' }
]

onMounted(async () => {
  const { data } = await api.get('/teams')
  teams.value = data.data
})

async function load() {
  if (!teamId.value) return
  const w = await api.get(`/reports/teams/${teamId.value}/wars`)
  wars.value = w.data.data
  const params = week.value ? { week: week.value } : {}
  const e = await api.get(`/reports/teams/${teamId.value}/evaluations`, { params })
  evals.value = e.data.data
}
</script>
