package com.dormitory.service;

import com.dormitory.dao.FeeDao;
import com.dormitory.dao.OperationLogDao;
import com.dormitory.entity.Fee;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class FeeService {

    private static final Logger logger = LoggerFactory.getLogger(FeeService.class);

    private final FeeDao feeDao;
    private final OperationLogDao operationLogDao;

    public FeeService() {
        this.feeDao = new FeeDao();
        this.operationLogDao = new OperationLogDao();
    }

    public List<Fee> findAll() {
        return feeDao.findAll();
    }

    public List<Fee> findByStudentId(Long studentId) {
        return feeDao.findByStudentId(studentId);
    }

    public List<Fee> findByStatus(String status) {
        return feeDao.findByStatus(status);
    }

    public Fee findById(Long id) {
        return feeDao.findById(id);
    }

    public void save(Fee fee) {
        feeDao.save(fee);
        log("新增费用", "费用管理", "新增费用记录, 学生ID: " + fee.getStudentId());
        logger.info("新增费用记录, 学生ID: {}", fee.getStudentId());
    }

    public void update(Fee fee) {
        feeDao.update(fee);
        log("修改费用", "费用管理", "修改费用记录ID: " + fee.getId());
        logger.info("修改费用记录ID: {}", fee.getId());
    }

    public void delete(Long id) {
        feeDao.delete(id);
        log("删除费用", "费用管理", "删除费用记录ID: " + id);
        logger.info("删除费用记录ID: {}", id);
    }

    public void markAsPaid(Long id) {
        feeDao.markAsPaid(id);
        log("标记已缴费", "费用管理", "标记费用已缴, 费用ID: " + id);
        logger.info("标记费用已缴, 费用ID: {}", id);
    }

    public void markAsOverdue(Long id) {
        feeDao.markAsOverdue(id);
        log("标记逾期", "费用管理", "标记费用逾期, 费用ID: " + id);
        logger.info("标记费用逾期, 费用ID: {}", id);
    }

    public int batchMarkOverdue() {
        int count = feeDao.batchMarkOverdue();
        log("批量标记逾期", "费用管理", "批量标记逾期账单, 共" + count + "条");
        logger.info("批量标记逾期账单, 共{}条", count);
        return count;
    }

    public int countByStatus(String status) {
        return feeDao.countByStatus(status);
    }

    private void log(String operation, String module, String detail) {
        OperationLog log = new OperationLog();
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser != null) {
            log.setUserId(currentUser.getId());
            log.setUsername(currentUser.getUsername());
        }
        log.setOperation(operation);
        log.setModule(module);
        log.setDetail(detail);
        operationLogDao.save(log);
    }
}
