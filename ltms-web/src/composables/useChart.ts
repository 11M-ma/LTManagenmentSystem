import * as echarts from 'echarts'
import { onUnmounted } from 'vue'

export function useChart() {
  let chartInstance: echarts.ECharts | null = null

  function initChart(dom: HTMLDivElement | HTMLCanvasElement): echarts.ECharts {
    if (chartInstance) {
      chartInstance.dispose()
    }
    chartInstance = echarts.init(dom)
    return chartInstance
  }

  function setOption(option: echarts.EChartsOption) {
    chartInstance?.setOption(option)
  }

  function resize() {
    chartInstance?.resize()
  }

  // 监听窗口大小变化
  const resizeHandler = () => resize()
  window.addEventListener('resize', resizeHandler)

  onUnmounted(() => {
    window.removeEventListener('resize', resizeHandler)
    chartInstance?.dispose()
  })

  return { initChart, setOption, resize }
}
