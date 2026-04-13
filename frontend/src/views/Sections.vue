<template>
  <v-row>
    <v-col cols="12">
      <v-card>
        <v-card-title class="d-flex justify-space-between">
          Sections
          <v-btn v-if="auth.isAdmin" color="primary" @click="dialog = true">New Section</v-btn>
        </v-card-title>
        <v-data-table :headers="headers" :items="sections" :items-per-page="20">
          <template #item.actions="{ item }">
            <v-btn size="small" @click="openWeek(item)" v-if="auth.isAdmin || auth.isInstructor">Set Active Week</v-btn>
          </template>
        </v-data-table>
      </v-card>
    </v-col>

    <v-dialog v-model="dialog" max-width="500">
      <v-card>
        <v-card-title>Create Section</v-card-title>
        <v-card-text>
          <v-text-field v-model="form.name" label="Section name" />
          <v-textarea v-model="form.description" label="Description" rows="2" />
          <v-text-field v-model.number="form.totalWeeks" label="Total weeks" type="number" />
          <v-select v-model="form.rubricId" :items="rubrics" item-title="name" item-value="id" label="Rubric" />
        </v-card-text>
        <v-alert v-if="error" type="error" class="mx-4 mb-2">{{ error }}</v-alert>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="dialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="save">Save</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <v-dialog v-model="weekDialog" max-width="500">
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
import { ref, onMounted } from 'vue'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const sections = ref([])
const rubrics = ref([])
const dialog = ref(false)
const weekDialog = ref(false)
const form = ref({ name: '', description: '', totalWeeks: 14, rubricId: null })
const weekForm = ref({ sectionId: null, weekNumber: 1, openDate: '', closeDate: '' })
const error = ref('')
const headers = [
  { title: 'Name', key: 'name' },
  { title: 'Active Week', key: 'activeWeek' },
  { title: 'Total Weeks', key: 'totalWeeks' },
  { title: 'Rubric', key: 'rubricName' },
  { title: '', key: 'actions', sortable: false }
]

async function load() {
  const { data } = await api.get('/sections')
  sections.value = data.data
  const r = await api.get('/rubrics')
  rubrics.value = r.data.data
}
onMounted(load)

async function save() {
  error.value = ''
  try {
    await api.post('/sections', form.value)
    dialog.value = false
    form.value = { name: '', description: '', totalWeeks: 14, rubricId: null }
    await load()
  } catch (e) {
    error.value = e.response?.data?.message || JSON.stringify(e.response?.data) || 'Failed'
  }
}

function openWeek(item) {
  weekForm.value = { sectionId: item.id, weekNumber: (item.activeWeek || 0) + 1, openDate: '', closeDate: '' }
  weekDialog.value = true
}

async function saveWeek() {
  await api.post(`/sections/${weekForm.value.sectionId}/active-week`, {
    weekNumber: weekForm.value.weekNumber,
    openDate: weekForm.value.openDate,
    closeDate: weekForm.value.closeDate
  })
  weekDialog.value = false
  await load()
}
</script>
