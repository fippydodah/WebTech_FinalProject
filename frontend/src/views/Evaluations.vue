<template>
  <v-card>
    <v-card-title>Peer Evaluations</v-card-title>
    <v-card-text v-if="auth.isStudent">
      <v-text-field v-model.number="weekNumber" label="Week" type="number" />
      <v-select v-model="evaluateeId" :items="teammates" item-title="email" item-value="id" label="Teammate to evaluate" />
      <div v-if="rubric">
        <h3 class="mt-4 mb-2">Scores</h3>
        <div v-for="c in rubric.criteria" :key="c.id" class="mb-3">
          <p class="mb-1">{{ c.name }} <span class="text-medium-emphasis">(0–{{ c.maxScore }})</span></p>
          <v-slider v-model="scores[c.id]" :min="0" :max="c.maxScore" :step="0.5" thumb-label />
        </div>
      </div>
      <v-textarea v-model="comments" label="Comments" rows="3" />
      <v-btn color="primary" @click="submit" :loading="saving">Submit Evaluation</v-btn>
      <v-alert v-if="msg" :type="error ? 'error' : 'success'" class="mt-3">{{ msg }}</v-alert>
    </v-card-text>
    <v-card-text v-else>
      <v-alert type="info">Use the Reports page to view aggregated evaluation data.</v-alert>
    </v-card-text>
  </v-card>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const weekNumber = ref(1)
const teammates = ref([])
const evaluateeId = ref(null)
const rubric = ref(null)
const scores = ref({})
const comments = ref('')
const saving = ref(false)
const msg = ref('')
const error = ref(false)

onMounted(async () => {
  if (!auth.isStudent) return
  await auth.refreshMe()
  if (!auth.user.teamId) return
  const team = await api.get(`/teams/${auth.user.teamId}`)
  teammates.value = team.data.data.members.filter(m => m.id !== auth.user.id)
  // Load section to get rubric
  const sect = await api.get(`/sections/${auth.user.sectionId}`)
  if (sect.data.data.rubricId) {
    const r = await api.get(`/rubrics/${sect.data.data.rubricId}`)
    rubric.value = r.data.data
    rubric.value.criteria.forEach(c => { scores.value[c.id] = 0 })
  }
})

async function submit() {
  saving.value = true; msg.value = ''; error.value = false
  try {
    const scoreList = Object.entries(scores.value).map(([k, v]) => ({ criterionId: Number(k), score: v }))
    await api.post('/evaluations', {
      evaluateeId: evaluateeId.value,
      weekNumber: weekNumber.value,
      comments: comments.value,
      scores: scoreList
    })
    msg.value = 'Evaluation submitted.'
  } catch (e) {
    error.value = true; msg.value = e.response?.data?.message || 'Failed'
  } finally {
    saving.value = false
  }
}
</script>
