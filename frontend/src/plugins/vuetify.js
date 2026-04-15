import 'vuetify/styles'
import { createVuetify } from 'vuetify'

export default createVuetify({
  theme: {
    defaultTheme: 'light',
    themes: {
      light: {
        colors: {
          primary: '#4D1979',          // TCU Purple
          'primary-darken-1': '#3A1258',
          secondary: '#8B5BB1',        // Light TCU purple
          'secondary-darken-1': '#6A3D99',
          background: '#F8F5FC',       // Very light purple tint
          surface: '#FFFFFF',
          error: '#B00020',
          info: '#4D1979',
          success: '#2E7D32',
          warning: '#E65100',
        }
      }
    }
  }
})
