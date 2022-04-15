import cn.hutool.core.io.FastByteArrayOutputStream;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.cgzd.common.account.dto.kts.backend.SchoolDto;
import com.cgzd.common.account.dto.kts.backend.user.SearchBaseParam;
import com.cgzd.common.account.dto.kts.backend.user.TrainingBackgroundDo;
import com.cgzd.common.account.dto.kts.backend.user.consultant.ConsultantTrainingBackgroundDto;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentAddParam;
import com.cgzd.common.account.dto.kts.backend.user.parent.ParentStudentInfo;
import com.cgzd.common.account.dto.kts.backend.user.student.StudentSearchParam;
import com.cgzd.common.util.JsonUtils;
import com.cgzd.domain.account.util.BCryptUtils;
import com.cgzd.domain.account.util.DateUtil;
import com.cgzd.domain.account.util.JacksonUtils;
import com.cgzd.domain.account.util.excel.ExcelData;
import com.cgzd.domain.account.util.excel.ExportExcelUtils;
import com.cgzd.domain.account.util.kts.KtsUserDataUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import org.junit.Test;

import javax.persistence.TableGenerator;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import static com.cgzd.domain.account.util.DateUtil.DATE_TIME_FORMAT_YYYY_MM_DD_HH_MI;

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
        System.out.println(JsonUtils.writeString(new StudentSearchParam()));
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        System.out.println(linkedHashMap.keySet().getClass());
    }
    @Test
    public void toParamsJson(){
        SchoolDto schoolDto = new SchoolDto();
        schoolDto.setSchools(0);
        schoolDto.setClasses(0);
        schoolDto.setGrades(0);

        ParentStudentInfo parentStudentInfo = new ParentStudentInfo();
        parentStudentInfo.setStudentRealName("");
        parentStudentInfo.setStudentNo("");
        parentStudentInfo.setStudentIdCard("");
        parentStudentInfo.setOfficeGradeClass(schoolDto);

        ParentAddParam parentAddParam = new ParentAddParam();
        parentAddParam.setRelation("");
        parentAddParam.setStudentInfo(parentStudentInfo);
        parentAddParam.setRealName("");
        parentAddParam.setPhone("");
        parentAddParam.setIdCard("");
        parentAddParam.setBirthday(new Date());
        parentAddParam.setRegionCodes(Lists.newArrayList());
        parentAddParam.setAvatar("");

        System.out.println(JSONUtil.toJsonPrettyStr(parentAddParam));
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

    @Test
    public void testParseJson(){
        try (FileInputStream fileInputStream=new FileInputStream("d:/temp/php_telescope.json");){
            String json = IoUtil.read(fileInputStream, Charset.forName("utf-8"));
            JSONObject jsonObject = JSONUtil.parseObj(json);
            JSONArray batchArray = jsonObject.getJSONArray("batch");
            for (int i = batchArray.size() - 1; i >= 0; i--) {

                JSONObject jsonObj = (JSONObject)batchArray.get(i);
                JSONObject content = jsonObj.getJSONObject("content");
                Object sql = content.get("sql");
                if (sql != null) {
                    System.out.println(sql);
                }
            }
//            batchArray.forEach(item->{
//                JSONObject jsonObj = (JSONObject)item;
//                JSONObject content = jsonObj.getJSONObject("content");
//                Object sql = content.get("sql");
//                if (sql != null) {
//                    System.out.println(sql);
//                }
//            });

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Test
    public void testSearchBaseParam(){
        SearchBaseParam searchBaseParam = new SearchBaseParam();
        searchBaseParam.setRegionList(Lists.newArrayList());
        searchBaseParam.setKeyword("");
        searchBaseParam.setSchools(0);
        searchBaseParam.setGrades(0);
        searchBaseParam.setClasses(0);
        searchBaseParam.setSource("");
        searchBaseParam.setPageNum(0);
        searchBaseParam.setPageSize(0);
        System.out.println(JSONUtil.toJsonStr(searchBaseParam));
    }
    @Test
    public void testPwdMatch(){
        String o=null;
        System.out.println(JSONUtil.toList(o, String.class));
        System.out.println(BCryptUtils.hashpw("123456"));
        StringJoiner stringJoiner = new StringJoiner(",", ",", "");
        stringJoiner.add("12");
//        System.out.println(stringJoiner);
        System.out.println(KtsUserDataUtil.convertRegionListToTrePath(Lists.newArrayList(1,2,3)));
        System.out.println(KtsUserDataUtil.convertRegionListToTrePath(null));
        System.out.println(String.class.isAssignableFrom(new Integer(1).getClass()));
    }

    @Test
    public void testB(){
        String train = "[\n" +
                "    {\n" +
                "        \"title\": \"新增一个培训名称\",\n" +
                "        \"end_at\": \"1648828800000\",\n" +
                "        \"orgname\": \"啊啊啊啊啊\",\n" +
                "        \"start_at\": \"1647619200000\"\n" +
                "    },\n" +
                "    {\n" +
                "        \"title\": \"H5培训名称\",\n" +
                "        \"end_at\": \"2022-05-30\",\n" +
                "        \"orgname\": \"H5培训机构\",\n" +
                "        \"start_at\": \"2f022-03-31\"\n" +
                "    }\n" +
                "]";
        List<ConsultantTrainingBackgroundDto> trainingBackgrounds= JacksonUtils.toBean(train, new TypeReference<List<ConsultantTrainingBackgroundDto>>() {});
//        ConsultantTrainingBackgroundDto trainingBackgroundDto = new ConsultantTrainingBackgroundDto();
//        trainingBackgroundDto.setEnd_at(new Date());
        System.out.println(JacksonUtils.toJSONString(trainingBackgrounds));
    }

    @Test
    public void testJson() throws FileNotFoundException {
//        String json =null;
//        List<TrainingBackgroundDo> trainingBackgroundsDos=JacksonUtils.toBean("", new TypeReference<List<TrainingBackgroundDo>>() {});
//        System.out.println(trainingBackgroundsDos);
//        System.out.println(JSONUtil.toList(json, String.class));
//        System.out.println(JSONUtil.toList("", String.class));
       // String read = IoUtil.read(new FileReader("d:/1.txt"), true);
      //  System.out.println(read);
//        JSONArray jsonArray = JSONUtil.readJSONArray(new File("d:/1.txt"), Charset.forName("utf-8"));
//        jsonArray.forEach(item->{
//            JSONObject jsonObject=(cn.hutool.json.JSONObject)item;
//            System.out.println(jsonObject.get("title"));
//        });
        Map<String, String> map = new HashMap<>();
        map.put("title","111");
        map.put("hour","24");
        String s = JSONUtil.toJsonStr(map);
        map.put("content",s);
        System.out.println(JSONUtil.toJsonStr(map));
    }

    @Test
    public void testDate(){
        String dateFormatStr = "2022-05-11 00:00:00";
        Date date = DateUtil.parseStrToDate(dateFormatStr, DATE_TIME_FORMAT_YYYY_MM_DD_HH_MI);
        System.out.println(DateUtil.addHour(date,-3).getTime());
    }

}
