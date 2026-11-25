package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.Employment;
import com.graduate.service.EmploymentService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * 就业信息控制器
 */
@RestController
@RequestMapping("/api/employment")
public class EmploymentController {
    @Resource
    private EmploymentService employmentService;

    /** 分页条件查询就业信息 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String employmentStatus,
                                 @RequestParam(required = false) String industry,
                                 @RequestParam(required = false) String graduateName,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(employmentService.getByCondition(employmentStatus, industry, graduateName, pageNum, pageSize));
    }

    /** 根据ID查询就业信息 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(employmentService.getById(id));
    }

    /** 根据毕业生ID查询就业信息 */
    @GetMapping("/graduate/{graduateId}")
    public Result getByGraduateId(@PathVariable Long graduateId) {
        return Result.success(employmentService.getByGraduateId(graduateId));
    }

    /** 新增就业信息 */
    @PostMapping
    public Result add(@RequestBody Employment employment) {
        employmentService.add(employment);
        return Result.success();
    }

    /** 修改就业信息 */
    @PutMapping
    public Result update(@RequestBody Employment employment) {
        employmentService.update(employment);
        return Result.success();
    }

    /** 删除就业信息 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        employmentService.delete(id);
        return Result.success();
    }

    /** 按就业状态统计 */
    @GetMapping("/stats/status")
    public Result countByStatus(@RequestParam(required = false) Long departmentId,
                                @RequestParam(required = false) Long majorId,
                                @RequestParam(required = false) Integer graduationYear) {
        return Result.success(employmentService.countGroupByStatus(departmentId, majorId, graduationYear));
    }

    /** 按行业统计就业分布 */
    @GetMapping("/stats/industry")
    public Result countByIndustry(@RequestParam(required = false) Long departmentId,
                                  @RequestParam(required = false) Long majorId,
                                  @RequestParam(required = false) Integer graduationYear) {
        return Result.success(employmentService.countByIndustry(departmentId, majorId, graduationYear));
    }

    /** 按薪资范围统计 */
    @GetMapping("/stats/salary")
    public Result countBySalaryRange(@RequestParam(required = false) Long departmentId,
                                     @RequestParam(required = false) Long majorId,
                                     @RequestParam(required = false) Integer graduationYear) {
        return Result.success(employmentService.countBySalaryRange(departmentId, majorId, graduationYear));
    }

    /** 按城市统计就业分布 */
    @GetMapping("/stats/city")
    public Result countByCity(@RequestParam(required = false) Long departmentId,
                              @RequestParam(required = false) Long majorId,
                              @RequestParam(required = false) Integer graduationYear) {
        return Result.success(employmentService.countByCity(departmentId, majorId, graduationYear));
    }

    /** 按院系统计就业分布 */
    @GetMapping("/stats/department")
    public Result countByDepartment(@RequestParam(required = false) Long departmentId,
                                    @RequestParam(required = false) Long majorId,
                                    @RequestParam(required = false) Integer graduationYear) {
        return Result.success(employmentService.countByDepartment(departmentId, majorId, graduationYear));
    }

    /** 按专业相关性统计 */
    @GetMapping("/stats/majorRelated")
    public Result countByMajorRelated(@RequestParam(required = false) Long departmentId,
                                      @RequestParam(required = false) Long majorId,
                                      @RequestParam(required = false) Integer graduationYear) {
        return Result.success(employmentService.countByMajorRelated(departmentId, majorId, graduationYear));
    }

    /** 按年份统计就业情况 */
    @GetMapping("/stats/year")
    public Result countByYear(@RequestParam(required = false) Long departmentId,
                              @RequestParam(required = false) Long majorId,
                              @RequestParam(required = false) Integer graduationYear) {
        return Result.success(employmentService.countByYear(departmentId, majorId, graduationYear));
    }

    /** 导出就业数据Excel */
    @GetMapping("/export")
    public void exportExcel(@RequestParam(required = false) Long departmentId,
                            @RequestParam(required = false) Long majorId,
                            @RequestParam(required = false) Integer graduationYear,
                            HttpServletResponse response) {
        try {
            List<Employment> list = employmentService.getAllFiltered(departmentId, majorId, graduationYear);
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("就业数据");

            // 表头
            String[] headers = {"序号", "毕业生姓名", "学号", "公司名称", "职位", "薪资范围", "行业", "城市", "就业状态", "专业对口", "入职日期"};
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4500);
            }

            // 数据行
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            for (int i = 0; i < list.size(); i++) {
                Employment emp = list.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(emp.getGraduateName() != null ? emp.getGraduateName() : "");
                row.createCell(2).setCellValue(emp.getStudentNo() != null ? emp.getStudentNo() : "");
                row.createCell(3).setCellValue(emp.getCompanyName() != null ? emp.getCompanyName() : "");
                row.createCell(4).setCellValue(emp.getJobTitle() != null ? emp.getJobTitle() : "");
                row.createCell(5).setCellValue(emp.getSalaryRange() != null ? emp.getSalaryRange() : "");
                row.createCell(6).setCellValue(emp.getIndustry() != null ? emp.getIndustry() : "");
                row.createCell(7).setCellValue(emp.getCity() != null ? emp.getCity() : "");
                row.createCell(8).setCellValue(emp.getEmploymentStatus() != null ? emp.getEmploymentStatus() : "");
                row.createCell(9).setCellValue(emp.getIsMajorRelated() != null && emp.getIsMajorRelated() == 1 ? "是" : "否");
                row.createCell(10).setCellValue(emp.getEntryDate() != null ? sdf.format(emp.getEntryDate()) : "");
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("就业数据报表.xlsx", "UTF-8"));
            OutputStream os = response.getOutputStream();
            workbook.write(os);
            os.flush();
            os.close();
            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
