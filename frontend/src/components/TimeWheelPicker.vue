<template>
  <div class="time-wheel-picker">
    <van-field
      v-model="displayTime"
      readonly
      clickable
      :label="label"
      :placeholder="placeholder"
      @click="showPicker = true"
    />
    
    <van-popup v-model:show="showPicker" position="bottom">
      <van-picker
        v-if="Array.isArray(columns) && columns.length > 0"
        :columns="columns"
        @confirm="onConfirm"
        @cancel="showPicker = false"
        :title="title"
      />
      <div v-else class="picker-loading">
        <van-loading>加载中...</van-loading>
      </div>
    </van-popup>
  </div>
</template>

<script>
import { ref, computed, watch } from 'vue'

export default {
  name: 'TimeWheelPicker',
  props: {
    modelValue: {
      type: String,
      default: ''
    },
    label: {
      type: String,
      default: '选择时间'
    },
    placeholder: {
      type: String,
      default: '请选择时间'
    },
    title: {
      type: String,
      default: '选择时间'
    },
    format: {
      type: String,
      default: 'HH:mm'
    }
  },
  emits: ['update:modelValue', 'change'],
  setup(props, { emit }) {
    const showPicker = ref(false)
    const selectedHour = ref('00')
    const selectedMinute = ref('00')

    // 生成小时选项 (00-23)
    const hourOptions = Array.from({ length: 24 }, (_, i) => {
      const hour = i.toString().padStart(2, '0')
      return { text: `${hour}时`, value: hour }
    })

    // 生成分钟选项 (00-59)
    const minuteOptions = Array.from({ length: 60 }, (_, i) => {
      const minute = i.toString().padStart(2, '0')
      return { text: `${minute}分`, value: minute }
    })

    const columns = ref([
      hourOptions,
      minuteOptions
    ])

    // 显示的时间文本
    const displayTime = computed(() => {
      if (!props.modelValue) return ''
      return props.modelValue
    })

    // 初始化选中值
    const initSelectedValues = () => {
      if (props.modelValue) {
        try {
          // 确保modelValue是字符串类型
          const timeString = String(props.modelValue)
          const [hour, minute] = timeString.split(':')
          selectedHour.value = hour || '00'
          selectedMinute.value = minute || '00'
        } catch (error) {
          console.error('初始化时间值失败:', error)
          selectedHour.value = '00'
          selectedMinute.value = '00'
        }
      }
    }

    // 确认选择
    const onConfirm = ({ selectedValues }) => {
      selectedHour.value = selectedValues[0]
      selectedMinute.value = selectedValues[1]
      
      const timeValue = `${selectedHour.value}:${selectedMinute.value}`
      emit('update:modelValue', timeValue)
      emit('change', timeValue)
      showPicker.value = false
    }

    // 监听modelValue变化
    watch(() => props.modelValue, () => {
      initSelectedValues()
    }, { immediate: true })

    return {
      showPicker,
      columns,
      displayTime,
      onConfirm
    }
  }
}
</script>

<style scoped>
.time-wheel-picker {
  width: 100%;
}

.picker-loading {
  padding: 40px;
  text-align: center;
  color: #666;
}
</style>