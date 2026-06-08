package com.dormitory.service;

import com.dormitory.config.AppConstants;
import com.dormitory.dao.FeeDao;
import com.dormitory.dao.OperationLogDao;
import com.dormitory.entity.Fee;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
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

    public int countByStatus(String status) {
        return feeDao.countByStatus(status);
    }

    public void save(Fee fee) {
        if (fee.getStatus() == null) {
            fee.setStatus(AppConstants.FEE_UNPAID);
        }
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

    public int batchMarkOverdue() {
        LocalDateTime now = LocalDateTime.now();
        List<Fee> eligibleFees = feeDao.findEligibleForOverdue(now);
        int count = feeDao.batchMarkOverdue(now);
        if (count > 0) {
            StringBuilder sb = new StringBuilder("批量标记逾期账单, 共标记 " + count + " 条: ");
            for (int i = 0; i < Math.min(eligibleFees.size(), 10); i++) {
                Fee f = eligibleFees.get(i);
                sb.append("\n- 学生: ").append(f.getStudentName())
                  .append("(").append(f.getStudentNo()).append("), ")
                  .append("金额: ¥").append(f.getAmount())
                  .append(", 截止日期: ").append(f.getDueDate() != null ? f.getDueDate().toLocalDate() : "-");
            }
            if (eligibleFees.size() > 10) {
                sb.append("\n... 以及其他 ").append(eligibleFees.size() - 10).append(" 条");
            }
            log("批量标记逾期", "费用管理", sb.toString());
            logger.info("批量标记逾期完成, 共标记 {} 条账单", count);
        }
        return count;
    }

    public List<Fee> findEligibleForOverdue() {
        return feeDao.findEligibleForOverdue(LocalDateTime.now());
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
