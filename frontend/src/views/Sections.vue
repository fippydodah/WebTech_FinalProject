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
              <v-list-item-subtitle class="text-caption">
                Teams: {{ (sectionTeamNames[s.id] ?? []).join(', ') || 'None' }}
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
            <v-btn size="small" class="mr-2" @click="openManageWeeks(selected)">Manage Weeks</v-btn>
            <v-btn size="small" color="primary" @click="openWeekDialog(selected)">Set Active Week</v-btn>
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
              <v-text-field v-model="form.startDate" label="Start date" type="date" :rules="dateRules" />
            </v-col>
            <v-col cols="6">
              <v-text-field v-model="form.endDate" label="End date" type="date" :rules="dateRules" />
            </v-col>
          </v-row>
          <v-text-field v-model.number="form.totalWeeks" label="Total weeks" type="number" />
          <v-select v-model="form.rubricId" :items="rubrics" item-title="name" item-value="id" label="Rubric" clearable />
          <div class="text-right mt-n2">
            <v-btn size="small" variant="text" color="primary" @click="goToCreateRubric">+ Create New Rubric</v-btn>
          </div>
        </v-card-text>
        <v-alert v-if="formError" type="error" class="mx-4 mb-2">{{ formError }}</v-alert>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="createDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="promptConfirm('create')">Create</v-btn>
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
              <v-text-field v-model="form.startDate" label="Start date" type="date" :rules="dateRules" />
            </v-col>
            <v-col cols="6">
              <v-text-field v-model="form.endDate" label="End date" type="date" :rules="dateRules" />
            </v-col>
          </v-row>
          <v-text-field v-model.number="form.totalWeeks" label="Total weeks" type="number" />
          <v-select v-model="form.rubricId" :items="rubrics" item-title="name" item-value="id" label="Rubric" clearable />
        </v-card-text>
        <v-alert v-if="formError" type="error" class="mx-4 mb-2">{{ formError }}</v-alert>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="editDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="promptConfirm('edit')">Save</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Confirmation dialog -->
    <v-dialog v-model="confirmDialog" max-width="360">
      <v-card>
        <v-card-title>Confirm</v-card-title>
        <v-card-text>Are you sure you want to save these changes?</v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="confirmDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="runConfirmed">Confirm</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- UC-6: Manage Weeks dialog (batch active/inactive setup) -->
    <v-dialog v-model="manageWeeksDialog" max-width="660" persistent>
      <v-card>
        <v-card-title>Manage Weeks — {{ manageWeeksSection?.name }}</v-card-title>
        <v-card-text>

          <!-- Step 1: configure active/inactive flags -->
          <div v-if="manageWeeksStep === 1">
            <v-alert type="info" variant="tonal" class="mb-3" density="compact">
              BR-2 defaults: Fall semesters mark weeks 5–15 active; Spring semesters mark weeks 1–15 active.
              Toggle a week <strong>off</strong> to mark it inactive (no WAR or peer-evaluation required).
            </v-alert>
            <v-btn
              size="small"
              variant="outlined"
              class="mb-4"
              :loading="manageWeeksLoading"
              @click="generateWeeks"
            >
              Re-generate from section dates (apply BR-2 defaults)
            </v-btn>
            <p v-if="!editableWeeks.length" class="text-medium-emphasis">
              No weeks found. Click the button above to generate them.
            </p>
            <v-list v-else lines="one" density="compact">
              <v-list-item v-for="w in editableWeeks" :key="w.weekNumber">
                <template #prepend>
                  <v-switch v-model="w.active" density="compact" hide-details class="mr-2" color="success" />
                </template>
                <v-list-item-title>
                  Week {{ w.weekNumber }}
                  <span class="text-caption text-medium-emphasis ml-2">
                    {{ w.openDate }} → {{ w.closeDate }}
                  </span>
                </v-list-item-title>
                <template #append>
                  <v-chip size="x-small" :color="w.active ? 'success' : 'default'">
                    {{ w.active ? 'Active' : 'Inactive' }}
                  </v-chip>
                </template>
              </v-list-item>
            </v-list>
          </div>

          <!-- Step 2: preview active weeks before confirming -->
          <div v-else>
            <p class="mb-2 font-weight-medium">Active weeks (students must submit WARs and peer evaluations):</p>
            <div class="mb-3">
              <v-chip
                v-for="w in editableWeeks.filter(w => w.active)"
                :key="w.weekNumber"
                color="success"
                class="mr-1 mb-1"
                size="small"
              >
                Week {{ w.weekNumber }} ({{ w.openDate }} → {{ w.closeDate }})
              </v-chip>
              <span v-if="!editableWeeks.some(w => w.active)" class="text-medium-emphasis">None</span>
            </div>
            <v-divider class="mb-3" />
            <p class="text-medium-emphasis text-caption">
              Inactive weeks:
              {{ editableWeeks.filter(w => !w.active).map(w => 'Week ' + w.weekNumber).join(', ') || 'None' }}
            </p>
          </div>

        </v-card-text>
        <v-alert v-if="manageWeeksError" type="error" class="mx-4 mb-2">{{ manageWeeksError }}</v-alert>
        <v-card-actions>
          <v-btn @click="manageWeeksDialog = false">Cancel</v-btn>
          <v-spacer />
          <v-btn v-if="manageWeeksStep === 1" color="primary" :disabled="!editableWeeks.length" @click="manageWeeksStep = 2">
            Preview →
          </v-btn>
          <template v-else>
            <v-btn variant="outlined" @click="manageWeeksStep = 1">← Back</v-btn>
            <v-btn color="primary" :loading="manageWeeksLoading" @click="saveWeeks">
              Confirm &amp; Save
            </v-btn>
          </template>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Active week dialog -->
    <v-dialog v-model="weekDialog" max-width="480">
      <v-card>
        <v-card-title>Set Active Week</v-card-title>
        <v-card-subtitle class="pb-1">
          Currently active:
          <strong>{{ selected?.activeWeek != null ? 'Week ' + selected.activeWeek : 'None' }}</strong>
        </v-card-subtitle>
        <v-divider />
        <v-card-text class="pt-3">
          <div v-if="weeksLoading" class="d-flex justify-center py-6">
            <v-progress-circular indeterminate color="primary" />
          </div>
          <template v-else-if="weeksList.length">
            <p class="text-body-2 text-medium-emphasis mb-2">Select the week to activate:</p>
            <v-list lines="two" density="compact" nav>
              <v-list-item
                v-for="w in weeksList"
                :key="w.weekNumber"
                :active="weekForm.weekNumber === w.weekNumber"
                :disabled="!w.active"
                color="primary"
                rounded="lg"
                @click="w.active && selectWeek(w)"
              >
                <template #prepend>
                  <v-avatar
                    size="36"
                    :color="w.weekNumber === selected?.activeWeek ? 'success' : (w.active ? 'primary' : 'surface-variant')"
                    class="text-caption font-weight-bold"
                  >
                    {{ w.weekNumber }}
                  </v-avatar>
                </template>
                <v-list-item-title>Week {{ w.weekNumber }}</v-list-item-title>
                <v-list-item-subtitle>{{ w.openDate }} → {{ w.closeDate }}</v-list-item-subtitle>
                <template #append>
                  <v-chip v-if="w.weekNumber === selected?.activeWeek" size="x-small" color="success">Current</v-chip>
                  <v-chip v-else-if="!w.active" size="x-small" variant="outlined">Inactive</v-chip>
                </template>
              </v-list-item>
            </v-list>
          </template>
          <v-alert v-else type="info" variant="tonal" density="compact">
            No weeks configured yet. Use <strong>Manage Weeks</strong> to set up the week schedule first.
          </v-alert>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="weekDialog = false">Cancel</v-btn>
          <v-btn color="primary" :disabled="!weekForm.weekNumber || weeksLoading" @click="saveWeek">
            Activate Week {{ weekForm.weekNumber ?? '' }}
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </v-row>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const sections = ref([])
const rubrics = ref([])
const selected = ref(null)
const sectionTeams = ref([])
const sectionUsers = ref([])
const sectionTeamNames = ref({})   // { [sectionId]: string[] } — for list view
const search = ref('')
const createDialog = ref(false)
const editDialog = ref(false)
const weekDialog = ref(false)
const confirmDialog = ref(false)
const pendingAction = ref(null)    // 'create' | 'edit'
const formError = ref('')
const editingId = ref(null)

// Set Active Week state
const weeksList = ref([])
const weeksLoading = ref(false)

// UC-6: Manage Weeks state
const manageWeeksDialog = ref(false)
const manageWeeksStep = ref(1)   // 1 = configure, 2 = preview
const manageWeeksSection = ref(null)
const editableWeeks = ref([])
const manageWeeksLoading = ref(false)
const manageWeeksError = ref('')

const dateRules = [v => !!v || 'Date is required']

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
  // Fetch team names for each section in parallel to display in the list view.
  const teamResults = await Promise.all(
    sections.value.map(s => api.get('/teams', { params: { sectionId: s.id } }))
  )
  const map = {}
  sections.value.forEach((s, i) => {
    map[s.id] = teamResults[i].data.data.map(t => t.name)
  })
  sectionTeamNames.value = map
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

async function openWeekDialog(s) {
  weekForm.value = { sectionId: s.id, weekNumber: null, openDate: '', closeDate: '' }
  weeksList.value = []
  weeksLoading.value = true
  weekDialog.value = true
  try {
    const { data } = await api.get(`/sections/${s.id}/weeks`)
    weeksList.value = data.data
    // Pre-select the next week after the current active one
    const next = data.data.find(w => w.active && w.weekNumber === (s.activeWeek ?? 0) + 1)
      ?? data.data.find(w => w.active && w.weekNumber > (s.activeWeek ?? 0))
    if (next) selectWeek(next)
  } catch {
    // leave list empty — alert shown in dialog
  } finally {
    weeksLoading.value = false
  }
}

function selectWeek(w) {
  weekForm.value.weekNumber = w.weekNumber
  weekForm.value.openDate = w.openDate
  weekForm.value.closeDate = w.closeDate
}

function goToCreateRubric() {
  createDialog.value = false
  router.push('/rubrics')
}

function promptConfirm(action) {
  pendingAction.value = action
  confirmDialog.value = true
}

function runConfirmed() {
  confirmDialog.value = false
  if (pendingAction.value === 'create') saveCreate()
  else if (pendingAction.value === 'edit') saveEdit()
  pendingAction.value = null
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

// UC-6: open the manage-weeks dialog, loading or generating weeks automatically
async function openManageWeeks(s) {
  manageWeeksSection.value = s
  manageWeeksStep.value = 1
  manageWeeksError.value = ''
  editableWeeks.value = []
  manageWeeksLoading.value = true
  manageWeeksDialog.value = true
  try {
    const { data } = await api.get(`/sections/${s.id}/weeks`)
    if (data.data.length === 0) {
      // No weeks configured yet — auto-generate with BR-2 defaults
      const gen = await api.post(`/sections/${s.id}/generate-weeks`)
      editableWeeks.value = gen.data.data.map(w => ({ ...w }))
    } else {
      editableWeeks.value = data.data.map(w => ({ ...w }))
    }
  } catch (e) {
    manageWeeksError.value = e.response?.data?.message || 'Failed to load weeks'
  } finally {
    manageWeeksLoading.value = false
  }
}

// UC-6 step: re-generate all weeks from section dates applying BR-2 defaults
async function generateWeeks() {
  manageWeeksLoading.value = true
  manageWeeksError.value = ''
  try {
    const { data } = await api.post(`/sections/${manageWeeksSection.value.id}/generate-weeks`)
    editableWeeks.value = data.data.map(w => ({ ...w }))
  } catch (e) {
    manageWeeksError.value = e.response?.data?.message || 'Failed to generate weeks'
  } finally {
    manageWeeksLoading.value = false
  }
}

// UC-6 final step: bulk-save the active/inactive flags chosen by the admin
async function saveWeeks() {
  manageWeeksLoading.value = true
  manageWeeksError.value = ''
  try {
    await api.put(`/sections/${manageWeeksSection.value.id}/weeks`, editableWeeks.value)
    manageWeeksDialog.value = false
    await load()
    if (selected.value?.id === manageWeeksSection.value.id) {
      await viewSection(manageWeeksSection.value.id)
    }
  } catch (e) {
    manageWeeksError.value = e.response?.data?.message || 'Failed to save weeks'
    manageWeeksStep.value = 1
  } finally {
    manageWeeksLoading.value = false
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
