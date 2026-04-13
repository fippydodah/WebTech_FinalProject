<template>
  <v-card>
    <v-card-title class="d-flex justify-space-between">
      Teams
      <v-btn v-if="auth.isAdmin || auth.isInstructor" color="primary" @click="dialog = true">New Team</v-btn>
    </v-card-title>
    <v-card-text>
      <v-select v-model="sectionId" :items="sections" item-title="name" item-value="id" label="Filter section" clearable @update:modelValue="load" />
      <v-list>
        <v-list-item v-for="t in teams" :key="t.id" :to="`/teams/${t.id}`">
          <v-list-item-title>{{ t.name }}</v-list-item-title>
          <v-list-item-subtitle>{{ t.sectionName }} · {{ t.members.length }} members</v-list-item-subtitle>
        </v-list-item>
      </v-list>
    </v-card-text>

    <v-dialog v-model="dialog" max-width="500">
      <v-card>
        <v-card-title>New Team</v-card-title>
        <v-card-text>
          <v-text-field v-model="form.name" label="Team name" />
          <v-textarea v-model="form.description" label="Description" rows="2" />
          <v-select v-model="form.sectionId" :items="sections" item-title="name" item-value="id" label="Section" />
        </v-card-text>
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
import { ref, onMounted } from 'vue'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const teams = ref([])
const sections = ref([])
const sectionId = ref(null)
const dialog = ref(false)
const form = ref({ name: '', description: '', sectionId: null })

async function load() {
  const params = sectionId.value ? { sectionId: sectionId.value } : {}
  const { data } = await api.get('/teams', { params })
  teams.value = data.data
}

onMounted(async () => {
  const s = await api.get('/sections')
  sections.value = s.data.data
  await load()
})

async function save() {
  await api.post('/teams', form.value)
  dialog.value = false
  form.value = { name: '', description: '', sectionId: null }
  await load()
}
</script>
