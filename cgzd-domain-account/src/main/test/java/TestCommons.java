import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONUtil;
import com.alibaba.nacos.client.utils.JSONUtils;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentExcelImportParam;
import com.cgzd.common.util.JsonUtils;
import com.cgzd.domain.account.util.excel.ExcelData;
import com.cgzd.domain.account.util.excel.ExportExcelUtils;
import com.google.common.collect.Lists;
import org.junit.Test;

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.StringJoiner;

/**
 * @author wangnan
 * @create 2022/2/12
 */
public class TestCommons {

    @Test
    public void test(){
        StringJoiner warnMsg = new StringJoiner(";",String.format("第%s行",1),";");
        System.out.println(warnMsg.length());
        System.out.println(UUID.randomUUID(true).toString());
        System.out.println(JsonUtils.writeString(new StudentExcelImportParam()));
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        System.out.println(linkedHashMap.keySet().getClass());
    }

    @Test
    public void testCreateExcel() {

        ExcelData data = new ExcelData();
        List<List<Object>> rows = new ArrayList<>();
        List row = new ArrayList<>();
        row.add("姓名001");
        row.add(6666);
        rows.add(row);
        data.setTitles(Lists.newArrayList("学生名称", "学生Id"));
        data.setRows(rows);
        data.setName("测试");

        try (FileOutputStream outputStream = new FileOutputStream("H:\\temp\\download-excel.xlsx");) {

            ExportExcelUtils.exportExcel(data, outputStream);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
