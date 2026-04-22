<template>
  <v-card>
    <v-card-title class="d-flex justify-space-between align-center">
      Teams
      <v-btn v-if="auth.isAdmin || auth.isInstructor" color="primary" size="small" @click="dialog = true">
        New Team
      </v-btn>
    </v-card-title>
    <v-card-text>
      <v-row dense class="mb-2">
        <v-col cols="12" sm="4">
          <v-select
            v-model="sectionId"
            :items="sections"
            item-title="name"
            item-value="id"
            label="Filter by section"
            clearable
            density="compact"
            @update:modelValue="load"
          />
        </v-col>
        <v-col cols="12" sm="4">
          <v-text-field
            v-model="nameFilter"
            label="Search by team name"
            prepend-inner-icon="mdi-magnify"
            clearable
            density="compact"
          />
        </v-col>
        <v-col cols="12" sm="4">
          <v-select
            v-model="instructorId"
            :items="instructors"
            :item-title="u => `${u.firstName ?? ''} ${u.lastName ?? ''}`.trim() || u.email"
            item-value="id"
            label="Filter by instructor"
            clearable
            density="compact"
          />
        </v-col>
      </v-row>

      <v-list>
        <v-list-item
          v-for="t in filteredTeams"
          :key="t.id"
          :to="`/teams/${t.id}`"
        >
          <v-list-item-title>{{ t.name }}</v-list-item-title>
          <v-list-item-subtitle>
            {{ t.sectionName }} ·
            {{ t.members?.length ?? 0 }} members ·
            {{ t.instructors?.length ?? 0 }} instructors
            <span v-if="t.websiteUrl"> · <a :href="t.websiteUrl" target="_blank" @click.stop>website</a></span>
          </v-list-item-subtitle>
          <template #append>
            <v-chip
              v-for="i in (t.instructors ?? [])"
              :key="i.id"
              size="x-small"
              class="ml-1"
            >
              {{ i.firstName }} {{ i.lastName }}
            </v-chip>
          </template>
        </v-list-item>
        <v-list-item v-if="!filteredTeams.length">
          <v-list-item-title class="text-medium-emphasis">No teams found.</v-list-item-title>
        </v-list-item>
      </v-list>
    </v-card-text>

    <v-dialog v-model="dialog" max-width="500">
      <v-card>
        <v-card-title>New Team</v-card-title>
        <v-card-text>
          <v-text-field v-model="form.name" label="Team name" />
          <v-textarea v-model="form.description" label="Description" rows="2" />
          <v-text-field v-model="form.websiteUrl" label="Website URL" />
          <v-select v-model="form.sectionId" :items="sections" item-title="name" item-value="id" label="Section" />
        </v-card-text>
        <v-alert v-if="formError" type="error" class="mx-4 mb-2">{{ formError }}</v-alert>
        <v-card-actions>
          <v-spacer />
          <v-btn @click="dialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="save">Save</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </v-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const teams = ref([])
const sections = ref([])
const instructors = ref([])
const sectionId = ref(null)
const nameFilter = ref('')
const instructorId = ref(null)
const dialog = ref(false)
const form = ref({ name: '', description: '', websiteUrl: '', sectionId: null })
const formError = ref('')

const filteredTeams = computed(() => {
  let result = teams.value
  if (nameFilter.value) {
    const q = nameFilter.value.toLowerCase()
    result = result.filter(t => t.name.toLowerCase().includes(q))
  }
  if (instructorId.value) {
    result = result.filter(t => t.instructors?.some(i => i.id === instructorId.value))
  }
  return result
})

async function load() {
  const params = sectionId.value ? { sectionId: sectionId.value } : {}
  const { data } = await api.get('/teams', { params })
  teams.value = data.data
}

onMounted(async () => {
  const promises = [api.get('/sections')]
  if (auth.isAdmin || auth.isInstructor) {
    promises.push(api.get('/users', { params: { role: 'INSTRUCTOR' } }))
  }
  const [s, u] = await Promise.all(promises)
  sections.value = s.data.data
  if (u) instructors.value = u.data.data
  await load()
})

async function save() {
  formError.value = ''
  try {
    await api.post('/teams', form.value)
    dialog.value = false
    form.value = { name: '', description: '', websiteUrl: '', sectionId: null }
    await load()
  } catch (e) {
    formError.value = e.response?.data?.message || 'Failed'
  }
}
</script>
