<template>
  <v-card>
    <v-card-title>Users</v-card-title>
    <v-card-text>
      <!-- Search filters (UC-15, UC-21) -->
      <v-row dense class="mb-2">
        <v-col cols="12" sm="2">
          <v-select
            v-model="filters.role"
            :items="['ADMIN', 'INSTRUCTOR', 'STUDENT']"
            label="Role"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
        <v-col cols="12" sm="2">
          <v-text-field
            v-model="filters.name"
            label="Name"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
        <v-col cols="12" sm="2">
          <v-text-field
            v-model="filters.email"
            label="Email"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
        <!-- UC-15 / UC-21: team name filter -->
        <v-col cols="12" sm="2">
          <v-text-field
            v-model="filters.teamName"
            label="Team name"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
        <v-col cols="12" sm="2">
          <v-select
            v-model="filters.sectionId"
            :items="sections"
            item-title="name"
            item-value="id"
            label="Section"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
        <!-- UC-21: status filter (Active / Deactivated) -->
        <v-col cols="12" sm="2">
          <v-select
            v-model="filters.active"
            :items="[{ title: 'Active', value: true }, { title: 'Deactivated', value: false }]"
            item-title="title"
            item-value="value"
            label="Status"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
      </v-row>

      <v-data-table :headers="headers" :items="users" :items-per-page="20">
        <template #item.name="{ item }">
          {{ item.firstName ?? '' }} {{ item.lastName ?? '' }}
        </template>
        <template #item.active="{ item }">
          <v-chip :color="item.active ? 'success' : 'error'" size="small">
            {{ item.active ? 'Active' : 'Inactive' }}
          </v-chip>
        </template>
        <template #item.actions="{ item }">
          <v-btn size="small" variant="text" @click="viewUser(item)">View</v-btn>
          <!-- UC-23 / UC-24: proper dialogs for instructors; simple toggle for others -->
          <template v-if="item.role === 'INSTRUCTOR'">
            <v-btn v-if="item.active" size="small" variant="text" color="warning"
                   @click="openDeactivate(item)">Deactivate</v-btn>
            <v-btn v-else size="small" variant="text" color="success"
                   @click="openReactivate(item)">Reactivate</v-btn>
          </template>
          <v-btn v-else size="small" variant="text" @click="toggleActive(item)">
            {{ item.active ? 'Deactivate' : 'Activate' }}
          </v-btn>
          <v-btn size="small" color="error" variant="text" class="ml-1" @click="del(item)">Delete</v-btn>
        </template>
      </v-data-table>
    </v-card-text>

    <!-- User detail dialog (UC-16, UC-22) -->
    <v-dialog v-model="detailDialog" max-width="700">
      <v-card v-if="detailUser">
        <v-card-title>
          {{ detailUser.firstName }} {{ detailUser.middleInitial ? detailUser.middleInitial + '. ' : '' }}{{ detailUser.lastName }}
          <v-chip :color="detailUser.active ? 'success' : 'error'" size="small" class="ml-2">
            {{ detailUser.active ? 'Active' : 'Inactive' }}
          </v-chip>
        </v-card-title>
        <v-card-text>
          <v-row dense>
            <v-col cols="6"><strong>Email:</strong> {{ detailUser.email }}</v-col>
            <v-col cols="6"><strong>Role:</strong> {{ detailUser.role }}</v-col>
            <v-col cols="6"><strong>Section:</strong> {{ detailUser.sectionName ?? '—' }}</v-col>
            <v-col cols="6"><strong>Team:</strong> {{ detailUser.teamName ?? '—' }}</v-col>
            <v-col v-if="detailUser.deactivationReason" cols="12">
              <strong>Deactivation reason:</strong> {{ detailUser.deactivationReason }}
            </v-col>
          </v-row>

          <!-- UC-22: supervised teams organized by section for instructors -->
          <template v-if="detailUser.role === 'INSTRUCTOR'">
            <v-divider class="my-3" />
            <div class="text-subtitle-1 mb-2">Supervised Teams</div>
            <div v-if="groupedSupervisedTeams.length">
              <div v-for="group in groupedSupervisedTeams" :key="group.section" class="mb-2">
                <p class="text-caption font-weight-bold text-uppercase">{{ group.section }}</p>
                <v-chip v-for="t in group.teams" :key="t.id" class="mr-1 mb-1" variant="outlined">
                  {{ t.name }}
                </v-chip>
              </div>
            </div>
            <p v-else class="text-medium-emphasis">No teams supervised.</p>
          </template>

          <!-- UC-16: WARs and peer evaluations for students -->
          <template v-if="detailUser.role === 'STUDENT'">
            <v-divider class="my-3" />
            <div class="text-subtitle-1 mb-2">Weekly Activity Reports</div>
            <div v-if="detailWars.length">
              <v-expansion-panels>
                <v-expansion-panel v-for="w in detailWars" :key="w.id">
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
            </div>
            <p v-else class="text-medium-emphasis">No WARs submitted.</p>

            <v-divider class="my-3" />
            <div class="text-subtitle-1 mb-2">Peer Evaluations Received</div>
            <div v-if="detailEvals.length">
              <v-expansion-panels>
                <v-expansion-panel v-for="e in detailEvals" :key="e.id">
                  <v-expansion-panel-title>
                    Week {{ e.weekNumber }} — from {{ e.evaluatorName }}
                  </v-expansion-panel-title>
                  <v-expansion-panel-text>
                    <v-table density="compact">
                      <tbody>
                        <tr v-for="s in e.scores" :key="s.criterionId">
                          <td>{{ s.criterionName }}</td>
                          <td>{{ s.score }}</td>
                        </tr>
                      </tbody>
                    </v-table>
                    <p v-if="e.comments" class="mt-2"><strong>Comments:</strong> {{ e.comments }}</p>
                  </v-expansion-panel-text>
                </v-expansion-panel>
              </v-expansion-panels>
            </div>
            <p v-else class="text-medium-emphasis">No evaluations received.</p>
          </template>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="detailDialog = false">Close</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- UC-23: Deactivate instructor dialog -->
    <v-dialog v-model="deactivateDialog.show" max-width="480" persistent>
      <v-card>
        <v-card-title>Deactivate Instructor</v-card-title>
        <v-card-text>
          <v-alert type="warning" variant="tonal" class="mb-4">
            <strong>Consequence:</strong> This instructor will no longer have access to the system.
            Their information and data will be kept and can be recovered in the future.
          </v-alert>
          <v-textarea
            v-model="deactivateDialog.reason"
            label="Reason for deactivation"
            rows="3"
            variant="outlined"
            :rules="[v => !!v?.trim() || 'Reason is required']"
          />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="deactivateDialog.show = false">Cancel</v-btn>
          <v-btn color="warning" :disabled="!deactivateDialog.reason?.trim()" @click="confirmDeactivate">
            Deactivate
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- UC-24: Reactivate instructor dialog -->
    <v-dialog v-model="reactivateDialog.show" max-width="420">
      <v-card>
        <v-card-title>Reactivate Instructor</v-card-title>
        <v-card-text>
          This instructor will regain access to the system and will be notified by email.
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="reactivateDialog.show = false">Cancel</v-btn>
          <v-btn color="success" @click="confirmReactivate">Reactivate</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </v-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../api'

const users = ref([])
const sections = ref([])
const filters = ref({ role: null, name: '', email: '', teamName: '', sectionId: null, active: null })
const detailDialog = ref(false)
const detailUser = ref(null)
const detailWars = ref([])
const detailEvals = ref([])

const deactivateDialog = ref({ show: false, userId: null, reason: '' })
const reactivateDialog = ref({ show: false, userId: null })

const headers = [
  { title: 'Name',    key: 'name' },
  { title: 'Email',   key: 'email' },
  { title: 'Role',    key: 'role' },
  { title: 'Section', key: 'sectionName' },
  { title: 'Team',    key: 'teamName' },
  { title: 'Status',  key: 'active' },
  { title: '',        key: 'actions', sortable: false }
]

// UC-22: group supervised teams by section name (section name desc order already from backend)
const groupedSupervisedTeams = computed(() => {
  const teams = detailUser.value?.supervisedTeams ?? []
  const map = {}
  for (const t of teams) {
    const key = t.sectionName || 'No Section'
    if (!map[key]) map[key] = []
    map[key].push(t)
  }
  return Object.entries(map)
    .sort(([a], [b]) => b.localeCompare(a)) // section name descending
    .map(([section, teams]) => ({ section, teams }))
})

async function load() {
  const params = {}
  if (filters.value.role) params.role = filters.value.role
  if (filters.value.name) params.name = filters.value.name
  if (filters.value.email) params.email = filters.value.email
  if (filters.value.teamName) params.teamName = filters.value.teamName
  if (filters.value.sectionId) params.sectionId = filters.value.sectionId
  // active can be false (falsy), so check explicitly
  if (filters.value.active !== null && filters.value.active !== undefined) params.active = filters.value.active
  const { data } = await api.get('/users', { params })
  users.value = data.data
}

onMounted(async () => {
  const s = await api.get('/sections')
  sections.value = s.data.data
  await load()
})

async function viewUser(item) {
  const { data } = await api.get(`/users/${item.id}`)
  detailUser.value = data.data
  detailWars.value = []
  detailEvals.value = []
  if (item.role === 'STUDENT') {
    const [w, e] = await Promise.all([
      api.get(`/reports/users/${item.id}/wars`),
      api.get(`/evaluations/received/${item.id}`)
    ])
    detailWars.value = w.data.data
    detailEvals.value = e.data.data
  }
  detailDialog.value = true
}

// UC-23: open deactivation dialog for an instructor
function openDeactivate(item) {
  deactivateDialog.value = { show: true, userId: item.id, reason: '' }
}
async function confirmDeactivate() {
  await api.patch(`/users/${deactivateDialog.value.userId}/deactivate`, {
    reason: deactivateDialog.value.reason
  })
  deactivateDialog.value.show = false
  await load()
}

// UC-24: open reactivation confirm dialog for an instructor
function openReactivate(item) {
  reactivateDialog.value = { show: true, userId: item.id }
}
async function confirmReactivate() {
  await api.patch(`/users/${reactivateDialog.value.userId}/active`, null, { params: { value: true } })
  reactivateDialog.value.show = false
  await load()
}

// Non-instructor toggle (no special dialog needed by spec)
async function toggleActive(item) {
  await api.patch(`/users/${item.id}/active`, null, { params: { value: !item.active } })
  await load()
}

async function del(item) {
  if (!confirm(`Permanently delete ${item.email} and all their WARs/evaluations?`)) return
  await api.delete(`/users/${item.id}`)
  await load()
}
</script>
