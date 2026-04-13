<template>
  <v-card>
    <v-card-title>Users</v-card-title>
    <v-card-text>
      <!-- Search filters -->
      <v-row dense class="mb-2">
        <v-col cols="12" sm="3">
          <v-select
            v-model="filters.role"
            :items="['ADMIN', 'INSTRUCTOR', 'STUDENT']"
            label="Role"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
        <v-col cols="12" sm="3">
          <v-text-field
            v-model="filters.name"
            label="Name"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
        <v-col cols="12" sm="3">
          <v-text-field
            v-model="filters.email"
            label="Email"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
        <v-col cols="12" sm="3">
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
          <v-btn size="small" variant="text" @click="toggleActive(item)">
            {{ item.active ? 'Deactivate' : 'Activate' }}
          </v-btn>
          <v-btn size="small" color="error" variant="text" class="ml-1" @click="del(item)">Delete</v-btn>
        </template>
      </v-data-table>
    </v-card-text>

    <!-- User detail dialog -->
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
          </v-row>

          <!-- WARs (students) -->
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
  </v-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const users = ref([])
const sections = ref([])
const filters = ref({ role: null, name: '', email: '', sectionId: null })
const detailDialog = ref(false)
const detailUser = ref(null)
const detailWars = ref([])
const detailEvals = ref([])

const headers = [
  { title: 'Name', key: 'name' },
  { title: 'Email', key: 'email' },
  { title: 'Role', key: 'role' },
  { title: 'Section', key: 'sectionName' },
  { title: 'Team', key: 'teamName' },
  { title: 'Status', key: 'active' },
  { title: '', key: 'actions', sortable: false }
]

async function load() {
  const params = {}
  if (filters.value.role) params.role = filters.value.role
  if (filters.value.name) params.name = filters.value.name
  if (filters.value.email) params.email = filters.value.email
  if (filters.value.sectionId) params.sectionId = filters.value.sectionId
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
