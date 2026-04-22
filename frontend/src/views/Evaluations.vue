<template>
  <v-card>
    <v-card-title>Peer Evaluations</v-card-title>

    <!-- Student view -->
    <v-card-text v-if="auth.isStudent">
      <v-tabs v-model="tab">
        <v-tab value="submit">Submit Evaluation</v-tab>
        <v-tab value="received">My Received Evaluations</v-tab>
      </v-tabs>

      <v-tabs-window v-model="tab">
        <!-- Submit tab -->
        <v-tabs-window-item value="submit">
          <!-- UC-28/BR-2: peer evaluations can only be submitted during an active week. -->
          <v-alert v-if="!hasActiveWeek" type="info" variant="tonal" class="mt-3">
            There is no active week currently open in your section. Peer evaluations can only be
            submitted during an active week. Please contact your instructor.
          </v-alert>

          <div v-else>
          <v-row class="mt-2">
            <v-col cols="12" sm="6">
              <!-- UC-28/BR-4: peer evaluation is always for the previous active week (read-only). -->
              <v-text-field v-model.number="weekNumber" label="Evaluating for week (previous active week)" type="number" :readonly="true" />
            </v-col>
            <v-col cols="12" sm="6">
              <v-select
                v-model="evaluateeId"
                :items="teammates"
                :item-title="u => `${u.firstName ?? ''} ${u.lastName ?? ''}`.trim() || u.email"
                item-value="id"
                label="Teammate to evaluate"
              />
            </v-col>
          </v-row>

          <div v-if="rubric">
            <h3 class="mt-2 mb-2">Scores</h3>
            <div v-for="c in rubric.criteria" :key="c.id" class="mb-4">
              <p class="mb-1">
                <strong>{{ c.name }}</strong>
                <span class="text-medium-emphasis ml-1">(0 – {{ c.maxScore }})</span>
              </p>
              <p v-if="c.description" class="text-caption mb-1">{{ c.description }}</p>
              <v-slider
                v-model="scores[c.id]"
                :min="0"
                :max="c.maxScore"
                :step="1"
                thumb-label
                show-ticks="always"
              />
            </div>
          </div>

          <v-textarea v-model="publicComments" label="Public comments (shared with evaluatee)" rows="3" />
          <v-textarea v-model="privateComments" label="Private comments (instructor only)" rows="2" />
          <v-btn color="primary" @click="submitEval" :loading="saving">Submit Evaluation</v-btn>
          <v-alert v-if="submitMsg" :type="submitError ? 'error' : 'success'" class="mt-3">
            {{ submitMsg }}
          </v-alert>
          </div><!-- end v-else (hasActiveWeek) -->
        </v-tabs-window-item>

        <!-- Received evaluations tab -->
        <v-tabs-window-item value="received">
          <div class="mt-3 mb-2 d-flex align-center gap-3">
            <v-text-field
              v-model.number="receivedWeek"
              label="Filter by week (optional)"
              type="number"
              clearable
              density="compact"
              style="max-width:200px"
              @update:modelValue="loadReceived"
            />
          </div>
          <div v-if="receivedEvals.length">
            <v-expansion-panels>
              <v-expansion-panel v-for="e in receivedEvals" :key="e.id">
                <v-expansion-panel-title>
                  Week {{ e.weekNumber }}
                </v-expansion-panel-title>
                <v-expansion-panel-text>
                  <v-table density="compact" class="mb-2">
                    <thead>
                      <tr>
                        <th>Criterion</th>
                        <th>Score</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="s in e.scores" :key="s.criterionId">
                        <td>{{ s.criterionName }}</td>
                        <td>{{ s.score }}</td>
                      </tr>
                    </tbody>
                  </v-table>
                  <!-- UC-29/BR-5: only public comments shown; evaluator name never shown. -->
                  <p v-if="e.publicComments"><strong>Comments:</strong> {{ e.publicComments }}</p>
                </v-expansion-panel-text>
              </v-expansion-panel>
            </v-expansion-panels>
          </div>
          <p v-else class="text-medium-emphasis mt-3">No evaluations received yet.</p>
        </v-tabs-window-item>
      </v-tabs-window>
    </v-card-text>

    <!-- Non-student view -->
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
const tab = ref('submit')
const weekNumber = ref(null)
const hasActiveWeek = ref(false)
const teammates = ref([])
const evaluateeId = ref(null)
const rubric = ref(null)
const scores = ref({})
const publicComments = ref('')
const privateComments = ref('')
const saving = ref(false)
const submitMsg = ref('')
const submitError = ref(false)

// Received evals
const receivedEvals = ref([])
const receivedWeek = ref(null)

onMounted(async () => {
  if (!auth.isStudent) return
  await auth.refreshMe()
  if (!auth.user.teamId) return

  const team = await api.get(`/teams/${auth.user.teamId}`)
  teammates.value = team.data.data.members.filter(m => m.id !== auth.user.id)

  const sect = await api.get(`/sections/${auth.user.sectionId}`)
  // UC-28/BR-4: default to the previous active week (read-only for the student).
  // BR-2: peer evaluations can only be submitted during an active week.
  hasActiveWeek.value = sect.data.data.activeWeek != null
  if (sect.data.data.activeWeek != null) {
    weekNumber.value = sect.data.data.activeWeek - 1
  }
  if (sect.data.data.rubricId) {
    const r = await api.get(`/rubrics/${sect.data.data.rubricId}`)
    rubric.value = r.data.data
    rubric.value.criteria.forEach(c => { scores.value[c.id] = 0 })
  }

  await loadReceived()
})

watch(tab, (v) => { if (v === 'received') loadReceived() })

async function loadReceived() {
  const params = receivedWeek.value ? { week: receivedWeek.value } : {}
  const { data } = await api.get('/evaluations/received/me', { params })
  receivedEvals.value = data.data
}

async function submitEval() {
  saving.value = true
  submitMsg.value = ''
  submitError.value = false
  try {
    const scoreList = Object.entries(scores.value).map(([k, v]) => ({ criterionId: Number(k), score: Math.round(v) }))
    await api.post('/evaluations', {
      evaluateeId: evaluateeId.value,
      weekNumber: weekNumber.value,
      publicComments: publicComments.value,
      privateComments: privateComments.value,
      scores: scoreList
    })
    submitMsg.value = 'Evaluation submitted.'
    await loadReceived()
  } catch (e) {
    submitError.value = true
    submitMsg.value = e.response?.data?.message || 'Failed'
  } finally {
    saving.value = false
  }
}
</script>
