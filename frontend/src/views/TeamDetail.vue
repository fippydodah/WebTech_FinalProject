<template>
  <div v-if="team">
    <!-- Header card with edit/delete -->
    <v-card class="mb-4">
      <v-card-title class="d-flex justify-space-between align-center flex-wrap">
        {{ team.name }}
        <div v-if="canEdit">
          <v-btn size="small" class="mr-2" @click="openEdit">Edit</v-btn>
          <v-btn size="small" color="error" @click="confirmDelete">Delete Team</v-btn>
        </div>
      </v-card-title>
      <v-card-subtitle>{{ team.sectionName }}</v-card-subtitle>
      <v-card-text>
        <p v-if="team.description">{{ team.description }}</p>
        <p v-if="team.websiteUrl">
          Website: <a :href="team.websiteUrl" target="_blank">{{ team.websiteUrl }}</a>
        </p>
      </v-card-text>
    </v-card>

    <v-row>
      <!-- Members (UC-12, UC-13) -->
      <v-col cols="12" md="6">
        <v-card>
          <v-card-title>Members</v-card-title>
          <v-list>
            <v-list-item v-for="m in team.members" :key="m.id">
              <v-list-item-title>{{ m.firstName }} {{ m.lastName }}</v-list-item-title>
              <v-list-item-subtitle>{{ m.email }}</v-list-item-subtitle>
              <template #append v-if="canEdit">
                <v-btn size="small" color="error" variant="text"
                       @click="openConfirm(`Remove ${m.firstName} ${m.lastName} from this team? They will be notified.`,
                                          () => doRemoveMember(m.id))">
                  Remove
                </v-btn>
              </template>
            </v-list-item>
            <v-list-item v-if="!team.members.length">
              <v-list-item-title class="text-medium-emphasis">No members yet.</v-list-item-title>
            </v-list-item>
          </v-list>
          <v-card-text v-if="canEdit">
            <v-select
              v-model="addUserId"
              :items="freeStudents"
              :item-title="u => `${u.firstName ?? ''} ${u.lastName ?? ''}`.trim() || u.email"
              item-value="id"
              label="Add student"
              clearable
              density="compact"
            />
            <v-btn color="primary" :disabled="!addUserId"
                   @click="openConfirm('Add this student to the team? They will be notified.',
                                       () => doAddMember())">
              Add Member
            </v-btn>
          </v-card-text>
        </v-card>
      </v-col>

      <!-- Instructors (UC-19, UC-20) -->
      <v-col cols="12" md="6">
        <v-card>
          <v-card-title>Instructors</v-card-title>
          <v-list>
            <v-list-item v-for="i in team.instructors" :key="i.id">
              <v-list-item-title>{{ i.firstName }} {{ i.lastName }}</v-list-item-title>
              <v-list-item-subtitle>{{ i.email }}</v-list-item-subtitle>
              <template #append v-if="auth.isAdmin">
                <v-btn size="small" color="error" variant="text"
                       @click="openConfirm(`Remove ${i.firstName} ${i.lastName} from this team? They will be notified.`,
                                          () => doRemoveInstructor(i.id))">
                  Remove
                </v-btn>
              </template>
            </v-list-item>
            <v-list-item v-if="!team.instructors.length">
              <v-list-item-title class="text-medium-emphasis">No instructors assigned.</v-list-item-title>
            </v-list-item>
          </v-list>
          <v-card-text v-if="auth.isAdmin">
            <v-select
              v-model="addInstId"
              :items="availableInstructors"
              :item-title="u => `${u.firstName ?? ''} ${u.lastName ?? ''}`.trim() || u.email"
              item-value="id"
              label="Add instructor"
              clearable
              density="compact"
            />
            <v-btn color="primary" :disabled="!addInstId"
                   @click="openConfirm('Assign this instructor to the team? They will be notified.',
                                       () => doAddInstructor())">
              Add Instructor
            </v-btn>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>

    <!-- Edit dialog -->
    <v-dialog v-model="editDialog" max-width="480">
      <v-card>
        <v-card-title>Edit Team</v-card-title>
        <v-card-text>
          <v-text-field v-model="editForm.name" label="Team name" />
          <v-textarea v-model="editForm.description" label="Description" rows="2" />
          <v-text-field v-model="editForm.websiteUrl" label="Website URL" />
        </v-card-text>
        <v-alert v-if="editError" type="error" class="mx-4 mb-2">{{ editError }}</v-alert>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="editDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="saveEdit">Save</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Delete confirmation dialog -->
    <v-dialog v-model="deleteDialog" max-width="420">
      <v-card>
        <v-card-title>Delete Team</v-card-title>
        <v-card-text>
          Are you sure you want to permanently delete <strong>{{ team.name }}</strong>?
          This will also delete all WARs and peer evaluations for this team. This cannot be undone.
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="deleteDialog = false">Cancel</v-btn>
          <v-btn color="error" @click="deleteTeam">Delete</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Generic action confirmation dialog (UC-12, UC-13, UC-19, UC-20) -->
    <v-dialog v-model="actionConfirm.show" max-width="420" persistent>
      <v-card>
        <v-card-title>Confirm</v-card-title>
        <v-card-text>{{ actionConfirm.msg }}</v-card-text>
        <v-alert v-if="actionError" type="error" class="mx-4 mb-2">{{ actionError }}</v-alert>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="actionConfirm.show = false; actionError = ''">Cancel</v-btn>
          <v-btn color="primary" :loading="actionConfirm.loading" @click="runConfirm">Confirm</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>

  <v-progress-circular v-else indeterminate class="ma-8" />
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const team = ref(null)
const allUsers = ref([])
const addUserId = ref(null)
const addInstId = ref(null)
const editDialog = ref(false)
const deleteDialog = ref(false)
const editError = ref('')
const editForm = ref({ name: '', description: '', websiteUrl: '' })

// Generic confirm dialog state
const pendingFn = ref(null)
const actionError = ref('')
const actionConfirm = ref({ show: false, msg: '', loading: false })

function openConfirm(msg, fn) {
  actionError.value = ''
  actionConfirm.value = { show: true, msg, loading: false }
  pendingFn.value = fn
}

async function runConfirm() {
  actionConfirm.value.loading = true
  actionError.value = ''
  try {
    await pendingFn.value()
    actionConfirm.value.show = false
    pendingFn.value = null
  } catch (e) {
    actionError.value = e.response?.data?.message || 'Operation failed'
  } finally {
    actionConfirm.value.loading = false
  }
}

const canEdit = computed(() => auth.isAdmin || auth.isInstructor)
const freeStudents = computed(() =>
  allUsers.value.filter(u => u.role === 'STUDENT' && !u.teamId && u.sectionId === team.value?.sectionId)
)
const availableInstructors = computed(() =>
  allUsers.value.filter(u => u.role === 'INSTRUCTOR' && !team.value?.instructors.some(i => i.id === u.id))
)

async function load() {
  const { data } = await api.get(`/teams/${route.params.id}`)
  team.value = data.data
  if (canEdit.value) {
    const u = await api.get('/users')
    allUsers.value = u.data.data
  }
}
onMounted(load)

function openEdit() {
  editForm.value = {
    name: team.value.name,
    description: team.value.description ?? '',
    websiteUrl: team.value.websiteUrl ?? ''
  }
  editError.value = ''
  editDialog.value = true
}

async function saveEdit() {
  editError.value = ''
  try {
    await api.put(`/teams/${team.value.id}`, {
      ...editForm.value,
      sectionId: team.value.sectionId
    })
    editDialog.value = false
    await load()
  } catch (e) {
    editError.value = e.response?.data?.message || 'Failed'
  }
}

function confirmDelete() {
  deleteDialog.value = true
}

async function deleteTeam() {
  await api.delete(`/teams/${team.value.id}`)
  router.push('/teams')
}

// Actual API calls — called after confirm dialog approval
async function doAddMember() {
  await api.post(`/teams/${team.value.id}/members/${addUserId.value}`)
  addUserId.value = null
  await load()
}

async function doRemoveMember(uid) {
  await api.delete(`/teams/${team.value.id}/members/${uid}`)
  await load()
}

async function doAddInstructor() {
  await api.post(`/teams/${team.value.id}/instructors/${addInstId.value}`)
  addInstId.value = null
  await load()
}

async function doRemoveInstructor(uid) {
  await api.delete(`/teams/${team.value.id}/instructors/${uid}`)
  await load()
}
</script>
