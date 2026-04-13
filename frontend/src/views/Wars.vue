<template>
  <v-row>
    <v-col cols="12" md="6" v-if="auth.isStudent">
      <v-card>
        <v-card-title>Submit Weekly Activity Report</v-card-title>
        <v-card-text>
          <v-form @submit.prevent="submit">
            <v-text-field v-model.number="form.weekNumber" type="number" label="Week number" />
            <v-textarea v-model="form.accomplishments" label="What did you accomplish this week?" rows="4" />
            <v-textarea v-model="form.plans" label="Plans for next week" rows="3" />
            <v-textarea v-model="form.issues" label="Issues / blockers" rows="2" />
            <v-text-field v-model.number="form.hoursSpent" type="number" label="Hours spent" />
            <v-btn type="submit" color="primary" :loading="saving">Submit</v-btn>
            <v-alert v-if="msg" :type="error ? 'error' : 'success'" class="mt-3">{{ msg }}</v-alert>
          </v-form>
        </v-card-text>
      </v-card>
    </v-col>
    <v-col cols="12" :md="auth.isStudent ? 6 : 12">
      <v-card>
        <v-card-title>{{ auth.isStudent ? 'My Reports' : 'Team Reports' }}</v-card-title>
        <v-card-text>
          <v-select v-if="!auth.isStudent" v-model="teamId" :items="teams" item-title="name" item-value="id" label="Team" @update:modelValue="loadTeam" />
          <v-list>
            <v-list-item v-for="w in wars" :key="w.id">
              <v-list-item-title>Week {{ w.weekNumber }} — {{ w.authorName }}</v-list-item-title>
              <v-list-item-subtitle>{{ w.accomplishments }}</v-list-item-subtitle>
            </v-list-item>
          </v-list>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const wars = ref([])
const teams = ref([])
const teamId = ref(null)
const form = ref({ weekNumber: 1, accomplishments: '', plans: '', issues: '', hoursSpent: 0 })
const saving = ref(false)
const msg = ref('')
const error = ref(false)

async function loadMine() {
  const { data } = await api.get('/wars/me')
  wars.value = data.data
}

async function loadTeam() {
  if (!teamId.value) return
  const { data } = await api.get(`/wars/team/${teamId.value}`)
  wars.value = data.data
}

onMounted(async () => {
  if (auth.isStudent) {
    await loadMine()
  } else {
    const { data } = await api.get('/teams')
    teams.value = data.data
  }
})

async function submit() {
  saving.value = true; msg.value = ''; error.value = false
  try {
    await api.post('/wars', form.value)
    msg.value = 'Submitted.'
    await loadMine()
  } catch (e) {
    error.value = true
    msg.value = e.response?.data?.message || 'Failed'
  } finally {
    saving.value = false
  }
}
</script>
