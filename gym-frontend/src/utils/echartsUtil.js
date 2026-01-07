// ECharts按需导入工具
// 需要使用的图表类型和组件可以在这里导入

// 导入ECharts核心模块
import * as echarts from 'echarts/core';

// 导入需要的图表类型
import {
  BarChart,
  LineChart,
  PieChart
} from 'echarts/charts';

// 导入需要的组件
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DatasetComponent,
  TransformComponent,
  ToolboxComponent
} from 'echarts/components';

// 导入渲染器
import { CanvasRenderer } from 'echarts/renderers';

// 注册使用的组件
echarts.use([
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DatasetComponent,
  TransformComponent,
  ToolboxComponent,
  BarChart,
  LineChart,
  PieChart,
  CanvasRenderer
]);

export default echarts;
