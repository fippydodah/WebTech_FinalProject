<template>
  <v-card>
    <v-card-title>Reports</v-card-title>
    <v-card-text>
      <v-tabs v-model="tab">
        <v-tab value="teamWar">Team WARs</v-tab>
        <v-tab value="teamEval">Team Evaluations</v-tab>
        <v-tab value="sectionEval">Section Evaluations</v-tab>
        <v-tab value="studentWar">Student WARs</v-tab>
        <v-tab value="studentEval">Student Evaluations</v-tab>
      </v-tabs>

      <v-tabs-window v-model="tab">

        <!-- UC-32: Team WAR summary -->
        <v-tabs-window-item value="teamWar">
          <v-row class="mt-3" dense>
            <v-col cols="12" sm="6">
              <v-select v-model="teamId" :items="teams" item-title="name" item-value="id"
                label="Team" @update:modelValue="loadTeamWars" />
            </v-col>
          </v-row>
          <v-data-table :headers="warSummaryHeaders" :items="teamWars" />
        </v-tabs-window-item>

        <!-- UC-31 (team level): Team peer eval summary -->
        <v-tabs-window-item value="teamEval">
          <v-row class="mt-3" dense>
            <v-col cols="12" sm="5">
              <v-select v-model="evalTeamId" :items="teams" item-title="name" item-value="id"
                label="Team" @update:modelValue="loadTeamEvals" />
            </v-col>
            <v-col cols="12" sm="3">
              <v-text-field v-model.number="evalWeek" label="Week (optional)" type="number"
                clearable @blur="loadTeamEvals" />
            </v-col>
          </v-row>
          <v-data-table :headers="evalSummaryHeaders" :items="teamEvals" />
        </v-tabs-window-item>

        <!-- UC-31 (section level): Section peer eval summary -->
        <v-tabs-window-item value="sectionEval">
          <v-row class="mt-3" dense>
            <v-col cols="12" sm="5">
              <v-select v-model="sectionId" :items="sections" item-title="name" item-value="id"
                label="Section" @update:modelValue="loadSectionEvals" />
            </v-col>
            <v-col cols="12" sm="3">
              <v-text-field v-model.number="sectionEvalWeek" label="Week (optional)" type="number"
                clearable @blur="loadSectionEvals" />
            </v-col>
          </v-row>
          <v-data-table :headers="sectionEvalHeaders" :items="sectionEvals" />
        </v-tabs-window-item>

        <!-- UC-34: Per-student WAR detail -->
        <v-tabs-window-item value="studentWar">
          <v-row class="mt-3" dense>
            <v-col cols="12" sm="5">
              <v-select v-model="studentWarId" :items="students"
                :item-title="u => `${u.firstName ?? ''} ${u.lastName ?? ''}`.trim() || u.email"
                item-value="id" label="Student" @update:modelValue="loadStudentWars" />
            </v-col>
          </v-row>
          <v-expansion-panels v-if="studentWars.length">
            <v-expansion-panel v-for="w in studentWars" :key="w.id">
              <v-expansion-panel-title>
                Week {{ w.weekNumber }}
                <span class="ml-2 text-caption text-medium-emphasis">{{ w.hoursSpent }}h</span>
              </v-expansion-panel-title>
              <v-expansion-panel-text>
                <p><strong>Accomplishments:</strong> {{ w.accomplishments }}</p>
                <p v-if="w.plans"><strong>Plans:</strong> {{ w.plans }}</p>
                <p v-if="w.issues"><strong>Issues:</strong> {{ w.issues }}</p>
              </v-expansion-panel-text>
            </v-expansion-panel>
          </v-expansion-panels>
          <p v-else class="text-medium-emphasis mt-3">No WARs found.</p>
        </v-tabs-window-item>

        <!-- UC-33: Per-student received evaluations -->
        <v-tabs-window-item value="studentEval">
          <v-row class="mt-3" dense>
            <v-col cols="12" sm="5">
              <v-select v-model="studentEvalId" :items="students"
                :item-title="u => `${u.firstName ?? ''} ${u.lastName ?? ''}`.trim() || u.email"
                item-value="id" label="Student" @update:modelValue="loadStudentEvals" />
            </v-col>
            <v-col cols="12" sm="3">
              <v-text-field v-model.number="studentEvalWeek" label="Week (optional)" type="number"
                clearable @blur="loadStudentEvals" />
            </v-col>
          </v-row>
          <v-expansion-panels v-if="studentEvals.length">
            <v-expansion-panel v-for="e in studentEvals" :key="e.id">
              <v-expansion-panel-title>
                Week {{ e.weekNumber }} — from {{ e.evaluatorName }}
              </v-expansion-panel-title>
              <v-expansion-panel-text>
                <v-table density="compact" class="mb-2">
                  <thead><tr><th>Criterion</th><th>Score</th></tr></thead>
                  <tbody>
                    <tr v-for="s in e.scores" :key="s.criterionId">
                      <td>{{ s.criterionName }}</td>
                      <td>{{ s.score }}</td>
                    </tr>
                  </tbody>
                </v-table>
                <p v-if="e.comments"><strong>Comments:</strong> {{ e.comments }}</p>
              </v-expansion-panel-text>
            </v-expansion-panel>
          </v-expansion-panels>
          <p v-else class="text-medium-emphasis mt-3">No evaluations found.</p>
        </v-tabs-window-item>

      </v-tabs-window>
    </v-card-text>
  </v-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const tab = ref('teamWar')

// Shared data
const teams = ref([])
const sections = ref([])
const students = ref([])

// Team WAR tab
const teamId = ref(null)
const teamWars = ref([])

// Team eval tab
const evalTeamId = ref(null)
const evalWeek = ref(null)
const teamEvals = ref([])

// Section eval tab
const sectionId = ref(null)
const sectionEvalWeek = ref(null)
const sectionEvals = ref([])

// Student WAR tab
const studentWarId = ref(null)
const studentWars = ref([])

// Student eval tab
const studentEvalId = ref(null)
const studentEvalWeek = ref(null)
const studentEvals = ref([])

const warSummaryHeaders = [
  { title: 'Student', key: 'name' },
  { title: 'WARs Submitted', key: 'warsSubmitted' },
  { title: 'Total Hours', key: 'totalHours' }
]
const evalSummaryHeaders = [
  { title: 'Student', key: 'name' },
  { title: 'Evaluations Received', key: 'evaluationsReceived' },
  { title: 'Average Score', key: 'averageScore' }
]
const sectionEvalHeaders = [
  { title: 'Student', key: 'name' },
  { title: 'Team', key: 'teamName' },
  { title: 'Evaluations Received', key: 'evaluationsReceived' },
  { title: 'Average Score', key: 'averageScore' }
]

onMounted(async () => {
  const [t, s, u] = await Promise.all([
    api.get('/teams'),
    api.get('/sections'),
    api.get('/users', { params: { role: 'STUDENT' } })
  ])
  teams.value = t.data.data
  sections.value = s.data.data
  students.value = u.data.data
})

async function loadTeamWars() {
  if (!teamId.value) return
  const { data } = await api.get(`/reports/teams/${teamId.value}/wars`)
  teamWars.value = data.data
}

async function loadTeamEvals() {
  if (!evalTeamId.value) return
  const params = evalWeek.value ? { week: evalWeek.value } : {}
  const { data } = await api.get(`/reports/teams/${evalTeamId.value}/evaluations`, { params })
  teamEvals.value = data.data
}

async function loadSectionEvals() {
  if (!sectionId.value) return
  const params = sectionEvalWeek.value ? { week: sectionEvalWeek.value } : {}
  const { data } = await api.get(`/reports/sections/${sectionId.value}/evaluations`, { params })
  sectionEvals.value = data.data
}

async function loadStudentWars() {
  if (!studentWarId.value) return
  const { data } = await api.get(`/reports/users/${studentWarId.value}/wars`)
  studentWars.value = data.data
}

async function loadStudentEvals() {
  if (!studentEvalId.value) return
  const params = studentEvalWeek.value ? { week: studentEvalWeek.value } : {}
  const { data } = await api.get(`/evaluations/received/${studentEvalId.value}`, { params })
  studentEvals.value = data.data
}
</script>
