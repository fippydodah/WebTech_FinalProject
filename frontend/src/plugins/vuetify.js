import 'vuetify/styles'
import { createVuetify } from 'vuetify'

export default createVuetify({
  theme: {
    defaultTheme: 'light',
    themes: {
      light: {
        colors: {
          primary: '#4d1979', // TCU purple
          secondary: '#a3a3a3'
        }
      }
    }
  }
})
