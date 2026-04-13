<template>
  <v-row>
    <!-- List panel -->
    <v-col cols="12" md="5">
      <v-card>
        <v-card-title class="d-flex justify-space-between align-center">
          Sections
          <v-btn v-if="auth.isAdmin" color="primary" size="small" @click="openCreate">New Section</v-btn>
        </v-card-title>
        <v-card-text>
          <v-text-field
            v-model="search"
            label="Search by name"
            prepend-inner-icon="mdi-magnify"
            clearable
            density="compact"
            @update:modelValue="load"
          />
          <v-list>
            <v-list-item
              v-for="s in sections"
              :key="s.id"
              @click="viewSection(s.id)"
              :active="selected?.id === s.id"
            >
              <v-list-item-title>{{ s.name }}</v-list-item-title>
              <v-list-item-subtitle>
                {{ s.startDate ? s.startDate + ' → ' + s.endDate : 'No dates set' }} ·
                Rubric: {{ s.rubricName ?? 'None' }}
              </v-list-item-subtitle>
            </v-list-item>
            <v-list-item v-if="!sections.length">
              <v-list-item-title class="text-medium-emphasis">No sections found</v-list-item-title>
            </v-list-item>
          </v-list>
        </v-card-text>
      </v-card>
    </v-col>

    <!-- Detail panel -->
    <v-col cols="12" md="7">
      <v-card v-if="selected">
        <v-card-title class="d-flex justify-space-between align-center">
          {{ selected.name }}
          <div v-if="auth.isAdmin">
            <v-btn size="small" class="mr-2" @click="openEdit(selected)">Edit</v-btn>
            <v-btn size="small" @click="openWeekDialog(selected)">Set Active Week</v-btn>
          </div>
        </v-card-title>
        <v-card-text>
          <v-row dense>
            <v-col cols="6"><strong>Start Date:</strong> {{ selected.startDate ?? '—' }}</v-col>
            <v-col cols="6"><strong>End Date:</strong> {{ selected.endDate ?? '—' }}</v-col>
            <v-col cols="6"><strong>Total Weeks:</strong> {{ selected.totalWeeks }}</v-col>
            <v-col cols="6"><strong>Active Week:</strong> {{ selected.activeWeek ?? '—' }}</v-col>
            <v-col cols="12"><strong>Rubric:</strong> {{ selected.rubricName ?? 'None' }}</v-col>
          </v-row>

          <v-divider class="my-3" />
          <div class="text-subtitle-1 mb-2">Teams</div>
          <div v-if="sectionTeams.length">
            <v-expansion-panels>
              <v-expansion-panel v-for="t in sectionTeams" :key="t.id">
                <v-expansion-panel-title>
                  {{ t.name }}
                  <span class="text-caption ml-2 text-medium-emphasis">{{ t.members.length }} members</span>
                </v-expansion-panel-title>
                <v-expansion-panel-text>
                  <p class="text-caption font-weight-bold">Members:</p>
                  <v-chip v-for="m in t.members" :key="m.id" class="mr-1 mb-1" size="small">
                    {{ m.firstName }} {{ m.lastName }}
                  </v-chip>
                  <p class="text-caption font-weight-bold mt-2">Instructors:</p>
                  <v-chip v-for="i in t.instructors" :key="i.id" class="mr-1 mb-1" color="primary" size="small">
                    {{ i.firstName }} {{ i.lastName }}
                  </v-chip>
                  <p v-if="t.websiteUrl" class="mt-2">
                    <a :href="t.websiteUrl" target="_blank">{{ t.websiteUrl }}</a>
                  </p>
                </v-expansion-panel-text>
              </v-expansion-panel>
            </v-expansion-panels>
          </div>
          <p v-else class="text-medium-emphasis">No teams yet.</p>

          <v-divider class="my-3" />
          <div class="text-subtitle-1 mb-2">Unassigned Students</div>
          <v-chip
            v-for="u in unassignedStudents"
            :key="u.id"
            class="mr-1 mb-1"
            size="small"
            color="warning"
          >
            {{ u.firstName }} {{ u.lastName }}
          </v-chip>
          <p v-if="!unassignedStudents.length" class="text-medium-emphasis">None.</p>

          <v-divider class="my-3" />
          <div class="text-subtitle-1 mb-2">Unassigned Instructors</div>
          <v-chip
            v-for="u in unassignedInstructors"
            :key="u.id"
            class="mr-1 mb-1"
            size="small"
            color="warning"
          >
            {{ u.firstName }} {{ u.lastName }}
          </v-chip>
          <p v-if="!unassignedInstructors.length" class="text-medium-emphasis">None.</p>
        </v-card-text>
      </v-card>
      <v-card v-else class="d-flex align-center justify-center" style="min-height:200px">
        <v-card-text class="text-center text-medium-emphasis">Select a section to view details</v-card-text>
      </v-card>
    </v-col>

    <!-- Create dialog -->
    <v-dialog v-model="createDialog" max-width="520">
      <v-card>
        <v-card-title>Create Section</v-card-title>
        <v-card-text>
          <v-text-field v-model="form.name" label="Section name" />
          <v-textarea v-model="form.description" label="Description" rows="2" />
          <v-row dense>
            <v-col cols="6">
              <v-text-field v-model="form.startDate" label="Start date" type="date" />
            </v-col>
            <v-col cols="6">
              <v-text-field v-model="form.endDate" label="End date" type="date" />
            </v-col>
          </v-row>
          <v-text-field v-model.number="form.totalWeeks" label="Total weeks" type="number" />
          <v-select v-model="form.rubricId" :items="rubrics" item-title="name" item-value="id" label="Rubric" clearable />
        </v-card-text>
        <v-alert v-if="formError" type="error" class="mx-4 mb-2">{{ formError }}</v-alert>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="createDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="saveCreate">Create</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Edit dialog -->
    <v-dialog v-model="editDialog" max-width="520">
      <v-card>
        <v-card-title>Edit Section</v-card-title>
        <v-card-text>
          <v-text-field v-model="form.name" label="Section name" />
          <v-textarea v-model="form.description" label="Description" rows="2" />
          <v-row dense>
            <v-col cols="6">
              <v-text-field v-model="form.startDate" label="Start date" type="date" />
            </v-col>
            <v-col cols="6">
              <v-text-field v-model="form.endDate" label="End date" type="date" />
            </v-col>
          </v-row>
          <v-text-field v-model.number="form.totalWeeks" label="Total weeks" type="number" />
          <v-select v-model="form.rubricId" :items="rubrics" item-title="name" item-value="id" label="Rubric" clearable />
        </v-card-text>
        <v-alert v-if="formError" type="error" class="mx-4 mb-2">{{ formError }}</v-alert>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="editDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="saveEdit">Save</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Active week dialog -->
    <v-dialog v-model="weekDialog" max-width="420">
      <v-card>
        <v-card-title>Set Active Week</v-card-title>
        <v-card-text>
          <v-text-field v-model.number="weekForm.weekNumber" label="Week number" type="number" />
          <v-text-field v-model="weekForm.openDate" label="Open date" type="date" />
          <v-text-field v-model="weekForm.closeDate" label="Close date" type="date" />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="weekDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="saveWeek">Activate</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </v-row>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const sections = ref([])
const rubrics = ref([])
const selected = ref(null)
const sectionTeams = ref([])
const sectionUsers = ref([])
const search = ref('')
const createDialog = ref(false)
const editDialog = ref(false)
const weekDialog = ref(false)
const formError = ref('')
const editingId = ref(null)

const emptyForm = () => ({ name: '', description: '', startDate: '', endDate: '', totalWeeks: 14, rubricId: null })
const form = ref(emptyForm())
const weekForm = ref({ sectionId: null, weekNumber: 1, openDate: '', closeDate: '' })

const unassignedStudents = computed(() =>
  sectionUsers.value.filter(u => u.role === 'STUDENT' && !u.teamId)
)
const unassignedInstructors = computed(() =>
  sectionUsers.value.filter(u => u.role === 'INSTRUCTOR' && !sectionTeams.value.some(t =>
    t.instructors.some(i => i.id === u.id)
  ))
)

async function load() {
  const params = search.value ? { name: search.value } : {}
  const { data } = await api.get('/sections', { params })
  sections.value = data.data
}

async function viewSection(id) {
  const { data } = await api.get(`/sections/${id}`)
  selected.value = data.data
  const [teamsRes, usersRes] = await Promise.all([
    api.get('/teams', { params: { sectionId: id } }),
    api.get('/users', { params: { sectionId: id } })
  ])
  sectionTeams.value = teamsRes.data.data
  sectionUsers.value = usersRes.data.data
}

function openCreate() {
  form.value = emptyForm()
  formError.value = ''
  createDialog.value = true
}

function openEdit(s) {
  editingId.value = s.id
  form.value = {
    name: s.name,
    description: s.description ?? '',
    startDate: s.startDate ?? '',
    endDate: s.endDate ?? '',
    totalWeeks: s.totalWeeks,
    rubricId: s.rubricId
  }
  formError.value = ''
  editDialog.value = true
}

function openWeekDialog(s) {
  weekForm.value = {
    sectionId: s.id,
    weekNumber: (s.activeWeek ?? 0) + 1,
    openDate: '',
    closeDate: ''
  }
  weekDialog.value = true
}

async function saveCreate() {
  formError.value = ''
  try {
    await api.post('/sections', form.value)
    createDialog.value = false
    await load()
  } catch (e) {
    formError.value = e.response?.data?.message || 'Failed'
  }
}

async function saveEdit() {
  formError.value = ''
  try {
    await api.put(`/sections/${editingId.value}`, form.value)
    editDialog.value = false
    await load()
    if (selected.value?.id === editingId.value) await viewSection(editingId.value)
  } catch (e) {
    formError.value = e.response?.data?.message || 'Failed'
  }
}

async function saveWeek() {
  await api.post(`/sections/${weekForm.value.sectionId}/active-week`, {
    weekNumber: weekForm.value.weekNumber,
    openDate: weekForm.value.openDate,
    closeDate: weekForm.value.closeDate
  })
  weekDialog.value = false
  await load()
  if (selected.value?.id === weekForm.value.sectionId) await viewSection(weekForm.value.sectionId)
}

onMounted(async () => {
  const r = await api.get('/rubrics')
  rubrics.value = r.data.data
  await load()
})
</script>
