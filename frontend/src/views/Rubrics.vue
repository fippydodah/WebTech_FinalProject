<template>
  <v-row>
    <v-col cols="12" md="5">
      <v-card>
        <v-card-title>Rubrics</v-card-title>
        <v-list>
          <v-list-item v-for="r in rubrics" :key="r.id" @click="select(r)">
            <v-list-item-title>{{ r.name }}</v-list-item-title>
            <v-list-item-subtitle>{{ r.criteria.length }} criteria</v-list-item-subtitle>
          </v-list-item>
        </v-list>
      </v-card>
    </v-col>
    <v-col cols="12" md="7">
      <v-card>
        <v-card-title>Create New Rubric</v-card-title>
        <v-card-text>
          <v-text-field v-model="name" label="Rubric name" />
          <div v-for="(c, i) in criteria" :key="i" class="d-flex gap-2 align-center mb-2">
            <v-text-field v-model="c.name" label="Criterion" density="compact" hide-details />
            <v-text-field v-model.number="c.maxScore" label="Max" type="number" density="compact" hide-details style="max-width:100px" />
            <v-btn icon="mdi-delete" variant="text" @click="criteria.splice(i, 1)" />
          </div>
          <v-btn @click="criteria.push({ name: '', description: '', maxScore: 5 })">Add Criterion</v-btn>
          <v-btn class="ml-2" color="primary" @click="save" :loading="saving">Save Rubric</v-btn>
          <v-alert v-if="error" type="error" class="mt-3">{{ error }}</v-alert>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const rubrics = ref([])
const name = ref('')
const criteria = ref([{ name: 'Quality of Work', description: '', maxScore: 5 }])
const saving = ref(false)
const error = ref('')

async function load() {
  const { data } = await api.get('/rubrics')
  rubrics.value = data.data
}
onMounted(load)

function select(r) {
  name.value = r.name + ' (copy)'
  criteria.value = r.criteria.map((c) => ({ name: c.name, description: c.description, maxScore: c.maxScore }))
}

async function save() {
  saving.value = true
  error.value = ''
  try {
    await api.post('/rubrics', { name: name.value, criteria: criteria.value })
    name.value = ''
    criteria.value = [{ name: '', description: '', maxScore: 5 }]
    await load()
  } catch (e) {
    error.value = e.response?.data?.message || 'Failed'
  } finally {
    saving.value = false
  }
}
</script>
