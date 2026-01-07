// Element Plus 按需导入配置
import { ElButton, ElInput, ElSelect, ElOption, ElTable, ElTableColumn, ElForm, ElFormItem, ElDialog, ElMessage, ElMessageBox } from 'element-plus';
import 'element-plus/dist/index.css';

export default {
  install(app) {
    app.use(ElButton);
    app.use(ElInput);
    app.use(ElSelect);
    app.use(ElOption);
    app.use(ElTable);
    app.use(ElTableColumn);
    app.use(ElForm);
    app.use(ElFormItem);
    app.use(ElDialog);
    app.config.globalProperties.$message = ElMessage;
    app.config.globalProperties.$confirm = ElMessageBox.confirm;
  }
};
