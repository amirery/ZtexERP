import Vue from 'vue'
import ElementUI from 'element-ui'
import moment from 'moment'
import 'element-ui/lib/theme-chalk/index.css'
import App from './App.vue'
import router from './router'
import './styles/index.css'
import { v4 as uuidv4 } from 'uuid'

Vue.config.productionTip = false
Vue.prototype.$uuid = uuidv4

Vue.use(ElementUI)
Vue.prototype.$moment = moment

new Vue({
  router,
  render: h => h(App)
}).$mount('#app')
