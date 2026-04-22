<template>
  <v-row>
    <!-- Submit / Edit form (students only) -->
    <v-col cols="12" md="5" v-if="auth.isStudent">
      <v-card>
        <v-card-title>{{ editing ? 'Edit Week ' + form.weekNumber + ' Report' : 'Submit Weekly Activity Report' }}</v-card-title>
        <v-card-text>
          <v-form @submit.prevent="submit">
            <!-- UC-27: student cannot select a future active week. -->
            <v-select
              v-if="!editing"
              v-model="form.weekNumber"
              :items="availableWeeks"
              item-title="label"
              item-value="weekNumber"
              label="Select week"
            />
            <v-text-field
              v-else
              v-model.number="form.weekNumber"
              type="number"
              label="Week number"
              readonly
            />
            <v-textarea v-model="form.accomplishments" label="What did you accomplish this week?" rows="4" />
            <v-textarea v-model="form.plans" label="Plans for next week" rows="3" />
            <v-textarea v-model="form.issues" label="Issues / blockers" rows="2" />
            <v-text-field v-model.number="form.hoursSpent" type="number" label="Hours spent" />
            <div class="d-flex gap-2">
              <v-btn type="submit" color="primary" :loading="saving">
                {{ editing ? 'Update' : 'Submit' }}
              </v-btn>
              <v-btn v-if="editing" variant="outlined" @click="cancelEdit">Cancel</v-btn>
            </div>
            <v-alert v-if="msg" :type="msgError ? 'error' : 'success'" class="mt-3">{{ msg }}</v-alert>
          </v-form>
        </v-card-text>
      </v-card>
    </v-col>

    <!-- WAR list -->
    <v-col cols="12" :md="auth.isStudent ? 7 : 12">
      <v-card>
        <v-card-title>{{ auth.isStudent ? 'My Reports' : 'Team Reports' }}</v-card-title>
        <v-card-text>
          <v-select
            v-if="!auth.isStudent"
            v-model="teamId"
            :items="teams"
            item-title="name"
            item-value="id"
            label="Team"
            @update:modelValue="loadTeam"
          />
          <v-expansion-panels v-if="wars.length">
            <v-expansion-panel v-for="w in wars" :key="w.id">
              <v-expansion-panel-title>
                Week {{ w.weekNumber }}
                <span class="ml-2 text-caption text-medium-emphasis">
                  {{ w.authorName }} · {{ w.hoursSpent }}h
                </span>
              </v-expansion-panel-title>
              <v-expansion-panel-text>
                <p><strong>Accomplishments:</strong> {{ w.accomplishments }}</p>
                <p v-if="w.plans"><strong>Plans:</strong> {{ w.plans }}</p>
                <p v-if="w.issues"><strong>Issues:</strong> {{ w.issues }}</p>
                <v-btn
                  v-if="auth.isStudent"
                  size="small"
                  class="mt-2"
                  @click="startEdit(w)"
                >
                  Edit
                </v-btn>
              </v-expansion-panel-text>
            </v-expansion-panel>
          </v-expansion-panels>
          <p v-else class="text-medium-emphasis">No reports yet.</p>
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
const editing = ref(null) // holds the WAR being edited (or null)
const availableWeeks = ref([])
const form = ref({ weekNumber: null, accomplishments: '', plans: '', issues: '', hoursSpent: 0 })
const saving = ref(false)
const msg = ref('')
const msgError = ref(false)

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
    // UC-27: load weeks for this section and filter out future ones.
    // BR-2: students may submit WARs outside active weeks, so we always
    // show all past/current weeks regardless of whether an activeWeek is set.
    if (auth.user?.sectionId) {
      const [sectResp, weeksResp] = await Promise.all([
        api.get(`/sections/${auth.user.sectionId}`),
        api.get(`/sections/${auth.user.sectionId}/weeks`)
      ])
      const sectionData = sectResp.data.data

      // End of today — UC-27: student cannot select a future week.
      const todayEnd = new Date()
      todayEnd.setHours(23, 59, 59, 999)

      const configuredWeeks = weeksResp.data.data
        .filter(w => new Date(w.openDate) <= todayEnd)
        .sort((a, b) => b.weekNumber - a.weekNumber)

      if (configuredWeeks.length > 0) {
        availableWeeks.value = configuredWeeks.map(w => ({
          weekNumber: w.weekNumber,
          label: `Week ${w.weekNumber}`
        }))
      } else {
        // Fallback: admin has not generated weeks yet — compute from section startDate.
        const startDate = new Date(sectionData.startDate + 'T00:00:00')
        const todayMidnight = new Date()
        todayMidnight.setHours(0, 0, 0, 0)
        if (todayMidnight >= startDate) {
          const weekCount = Math.floor((todayMidnight - startDate) / (7 * 24 * 60 * 60 * 1000)) + 1
          const totalWeeks = sectionData.totalWeeks || 16
          const maxWeek = Math.min(weekCount, totalWeeks)
          availableWeeks.value = Array.from({ length: maxWeek }, (_, i) => ({
            weekNumber: maxWeek - i,
            label: `Week ${maxWeek - i}`
          }))
        }
      }

      // Default to the current active week (if set) or the most recent available week.
      form.value.weekNumber = sectionData.activeWeek ?? availableWeeks.value[0]?.weekNumber ?? null
    }
  } else {
    const { data } = await api.get('/teams')
    teams.value = data.data
  }
})

function startEdit(w) {
  editing.value = w
  form.value = {
    weekNumber: w.weekNumber,
    accomplishments: w.accomplishments,
    plans: w.plans ?? '',
    issues: w.issues ?? '',
    hoursSpent: w.hoursSpent ?? 0
  }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function cancelEdit() {
  editing.value = null
  form.value = { weekNumber: availableWeeks.value[0]?.weekNumber ?? null, accomplishments: '', plans: '', issues: '', hoursSpent: 0 }
  msg.value = ''
}

async function submit() {
  saving.value = true
  msg.value = ''
  msgError.value = false
  try {
    // The backend upserts by (authorId, weekNumber), so POST handles both create and update
    await api.post('/wars', form.value)
    msg.value = editing.value ? 'Report updated.' : 'Submitted.'
    editing.value = null
    form.value = { weekNumber: availableWeeks.value[0]?.weekNumber ?? null, accomplishments: '', plans: '', issues: '', hoursSpent: 0 }
    await loadMine()
  } catch (e) {
    msgError.value = true
    msg.value = e.response?.data?.message || 'Failed'
  } finally {
    saving.value = false
  }
}
</script>
