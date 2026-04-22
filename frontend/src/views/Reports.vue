<template>
  <v-card>
    <v-card-title>Reports</v-card-title>
    <v-card-text>
      <v-tabs v-model="tab">
        <v-tab value="teamWar">Team WARs (UC-32)</v-tab>
        <v-tab value="teamEval">Team Evaluations (UC-31)</v-tab>
        <v-tab value="sectionEval">Section Evaluations (UC-31)</v-tab>
        <v-tab value="studentWar">Student WAR Detail (UC-34)</v-tab>
        <v-tab value="studentEval">Student Eval Report (UC-33)</v-tab>
      </v-tabs>

      <v-tabs-window v-model="tab">

        <!-- UC-32: Team WAR summary with optional week filter -->
        <v-tabs-window-item value="teamWar">
          <v-row class="mt-3" dense>
            <v-col cols="12" sm="5">
              <v-select v-model="teamId" :items="teams" item-title="name" item-value="id"
                label="Team" @update:modelValue="loadTeamWars" />
            </v-col>
            <v-col cols="12" sm="3">
              <v-text-field v-model.number="warWeek" label="Week (optional)" type="number"
                clearable @blur="loadTeamWars" />
            </v-col>
          </v-row>
          <!-- UC-32: flag students who did not turn in their WAR -->
          <v-alert v-if="warWeek && didNotSubmitWar.length" type="warning" variant="tonal"
            class="mb-3" rounded="lg">
            Did not submit WAR for week {{ warWeek }}:
            <strong>{{ didNotSubmitWar.join(', ') }}</strong>
          </v-alert>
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
          <!-- UC-31: flag students who did not turn in their peer evaluation -->
          <v-alert v-if="didNotSubmitEval.length" type="warning" variant="tonal"
            class="mb-3" rounded="lg">
            Did not submit peer evaluation:
            <strong>{{ didNotSubmitEval.join(', ') }}</strong>
          </v-alert>
          <v-data-table :headers="evalSummaryHeaders" :items="teamEvals">
            <template #item.comments="{ item }">
              <div v-for="(c, i) in item.comments" :key="i" class="py-1">
                <span class="font-weight-medium">{{ c.commentedBy }}:</span>
                {{ c.publicComments || '—' }}
                <span v-if="c.privateComments" class="text-caption text-medium-emphasis ml-1">
                  [private: {{ c.privateComments }}]
                </span>
              </div>
            </template>
          </v-data-table>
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
          <!-- UC-31: flag students who did not turn in their peer evaluation -->
          <v-alert v-if="didNotSubmitSectionEval.length" type="warning" variant="tonal"
            class="mb-3" rounded="lg">
            Did not submit peer evaluation:
            <strong>{{ didNotSubmitSectionEval.join(', ') }}</strong>
          </v-alert>
          <v-data-table :headers="sectionEvalHeaders" :items="sectionEvals">
            <template #item.comments="{ item }">
              <div v-for="(c, i) in item.comments" :key="i" class="py-1">
                <span class="font-weight-medium">{{ c.commentedBy }}:</span>
                {{ c.publicComments || '—' }}
                <span v-if="c.privateComments" class="text-caption text-medium-emphasis ml-1">
                  [private: {{ c.privateComments }}]
                </span>
              </div>
            </template>
          </v-data-table>
        </v-tabs-window-item>

        <!-- UC-34: Per-student WAR detail with start/end week range -->
        <v-tabs-window-item value="studentWar">
          <v-row class="mt-3" dense>
            <v-col cols="12" sm="4">
              <v-select v-model="studentWarId" :items="students"
                :item-title="u => `${u.firstName ?? ''} ${u.lastName ?? ''}`.trim() || u.email"
                item-value="id" label="Student" @update:modelValue="loadStudentWars" />
            </v-col>
            <v-col cols="12" sm="2">
              <v-text-field v-model.number="studentWarStartWeek" label="Start week" type="number"
                clearable @blur="loadStudentWars" />
            </v-col>
            <v-col cols="12" sm="2">
              <v-text-field v-model.number="studentWarEndWeek" label="End week" type="number"
                clearable @blur="loadStudentWars" />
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

        <!-- UC-33: Per-student peer eval report aggregated by week, with start/end range -->
        <v-tabs-window-item value="studentEval">
          <v-row class="mt-3" dense>
            <v-col cols="12" sm="4">
              <v-select v-model="studentEvalId" :items="students"
                :item-title="u => `${u.firstName ?? ''} ${u.lastName ?? ''}`.trim() || u.email"
                item-value="id" label="Student" @update:modelValue="loadStudentEvals" />
            </v-col>
            <v-col cols="12" sm="2">
              <v-text-field v-model.number="studentEvalStartWeek" label="Start week" type="number"
                clearable @blur="loadStudentEvals" />
            </v-col>
            <v-col cols="12" sm="2">
              <v-text-field v-model.number="studentEvalEndWeek" label="End week" type="number"
                clearable @blur="loadStudentEvals" />
            </v-col>
          </v-row>
          <!-- UC-33: columns per spec: Week, Grade, Commented by, Public comments, Private comments -->
          <v-expansion-panels v-if="studentEvals.length">
            <v-expansion-panel v-for="e in studentEvals" :key="e.weekNumber">
              <v-expansion-panel-title>
                Week {{ e.weekNumber }}
                <span class="ml-3 font-weight-bold">{{ e.grade }}</span>
              </v-expansion-panel-title>
              <v-expansion-panel-text>
                <v-table density="compact">
                  <thead>
                    <tr>
                      <th>Commented by</th>
                      <th>Public comments</th>
                      <th>Private comments</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="(c, i) in e.comments" :key="i">
                      <td>{{ c.commentedBy }}</td>
                      <td>{{ c.publicComments || '—' }}</td>
                      <td>{{ c.privateComments || '—' }}</td>
                    </tr>
                    <tr v-if="!e.comments.length">
                      <td colspan="3" class="text-medium-emphasis">No evaluations received.</td>
                    </tr>
                  </tbody>
                </v-table>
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

// Team WAR tab (UC-32)
const teamId = ref(null)
const warWeek = ref(null)
const teamWars = ref([])
const didNotSubmitWar = ref([])

// Team eval tab (UC-31 team-level)
const evalTeamId = ref(null)
const evalWeek = ref(null)
const teamEvals = ref([])
const didNotSubmitEval = ref([])

// Section eval tab (UC-31 section-level)
const sectionId = ref(null)
const sectionEvalWeek = ref(null)
const sectionEvals = ref([])
const didNotSubmitSectionEval = ref([])

// Student WAR tab (UC-34)
const studentWarId = ref(null)
const studentWarStartWeek = ref(null)
const studentWarEndWeek = ref(null)
const studentWars = ref([])

// Student eval tab (UC-33)
const studentEvalId = ref(null)
const studentEvalStartWeek = ref(null)
const studentEvalEndWeek = ref(null)
const studentEvals = ref([])

// UC-32 headers: Student name, WARs submitted, total hours, did-not-submit flag
const warSummaryHeaders = [
  { title: 'Student', key: 'name' },
  { title: 'WARs Submitted', key: 'warsSubmitted' },
  { title: 'Total Hours', key: 'totalHours' },
  { title: 'Did Not Submit WAR', key: 'didNotSubmitWar' }
]

// UC-31 headers: Student, Grade (X/maxScore), Evaluations received, Did not submit, Comments
const evalSummaryHeaders = [
  { title: 'Student', key: 'name' },
  { title: 'Grade', key: 'grade' },
  { title: 'Evaluations Received', key: 'evaluationsReceived' },
  { title: 'Did Not Submit Eval', key: 'didNotSubmitEval' },
  { title: 'Comments', key: 'comments', sortable: false }
]

const sectionEvalHeaders = [
  { title: 'Student', key: 'name' },
  { title: 'Team', key: 'teamName' },
  { title: 'Grade', key: 'grade' },
  { title: 'Evaluations Received', key: 'evaluationsReceived' },
  { title: 'Did Not Submit Eval', key: 'didNotSubmitEval' },
  { title: 'Comments', key: 'comments', sortable: false }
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
  const params = {}
  if (warWeek.value) params.week = warWeek.value
  const { data } = await api.get(`/reports/teams/${teamId.value}/wars`, { params })
  teamWars.value = data.data
  // UC-32: collect names of members who did not submit their WAR
  didNotSubmitWar.value = data.data
    .filter(r => r.didNotSubmitWar)
    .map(r => r.name)
}

async function loadTeamEvals() {
  if (!evalTeamId.value) return
  const params = evalWeek.value ? { week: evalWeek.value } : {}
  const { data } = await api.get(`/reports/teams/${evalTeamId.value}/evaluations`, { params })
  teamEvals.value = data.data
  // UC-31: collect names of members who did not submit their peer evaluation
  didNotSubmitEval.value = data.data
    .filter(r => r.didNotSubmitEval)
    .map(r => r.name)
}

async function loadSectionEvals() {
  if (!sectionId.value) return
  const params = sectionEvalWeek.value ? { week: sectionEvalWeek.value } : {}
  const { data } = await api.get(`/reports/sections/${sectionId.value}/evaluations`, { params })
  sectionEvals.value = data.data
  didNotSubmitSectionEval.value = data.data
    .filter(r => r.didNotSubmitEval)
    .map(r => r.name)
}

// UC-34: student WAR detail with start/end week range
async function loadStudentWars() {
  if (!studentWarId.value) return
  const params = {}
  if (studentWarStartWeek.value) params.startWeek = studentWarStartWeek.value
  if (studentWarEndWeek.value) params.endWeek = studentWarEndWeek.value
  const { data } = await api.get(`/reports/users/${studentWarId.value}/wars`, { params })
  studentWars.value = data.data
}

// UC-33: student peer eval report with start/end week range
async function loadStudentEvals() {
  if (!studentEvalId.value) return
  const params = {}
  if (studentEvalStartWeek.value) params.startWeek = studentEvalStartWeek.value
  if (studentEvalEndWeek.value) params.endWeek = studentEvalEndWeek.value
  const { data } = await api.get(`/reports/users/${studentEvalId.value}/evaluations`, { params })
  studentEvals.value = data.data
}
</script>
