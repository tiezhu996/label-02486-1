package com.dormitory.service;

import com.dormitory.dao.OperationLogDao;
import com.dormitory.dao.RepairRequestDao;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.RepairRequest;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class RepairService {

    private static final Logger logger = LoggerFactory.getLogger(RepairService.class);

    private final RepairRequestDao repairRequestDao;
    private final OperationLogDao operationLogDao;

    public RepairService() {
        this.repairRequestDao = new RepairRequestDao();
        this.operationLogDao = new OperationLogDao();
    }

    public List<RepairRequest> findAll() {
        return repairRequestDao.findAll();
    }

    public List<RepairRequest> findByStudentId(Long studentId) {
        return repairRequestDao.findByStudentId(studentId);
    }

    public List<RepairRequest> findByMaintenanceUserId(Long maintenanceUserId) {
        return repairRequestDao.findByMaintenanceUserId(maintenanceUserId);
    }

    public List<RepairRequest> findByStatus(String status) {
        return repairRequestDao.findByStatus(status);
    }

    public RepairRequest findById(Long id) {
        return repairRequestDao.findById(id);
    }

    public void save(RepairRequest repairRequest) {
        repairRequestDao.save(repairRequest);
        log("新增报修", "报修管理", "新增报修记录, 学生ID: " + repairRequest.getStudentId());
        logger.info("新增报修记录, 学生ID: {}", repairRequest.getStudentId());
    }

    public void update(RepairRequest repairRequest) {
        repairRequestDao.update(repairRequest);
        log("修改报修", "报修管理", "修改报修记录ID: " + repairRequest.getId());
        logger.info("修改报修记录ID: {}", repairRequest.getId());
    }

    public void assign(Long id, Long maintenanceUserId) {
        repairRequestDao.assign(id, maintenanceUserId);
        log("分配维修人员", "报修管理", "报修ID: " + id + " 分配给维修人员ID: " + maintenanceUserId);
        logger.info("报修ID: {} 分配给维修人员ID: {}", id, maintenanceUserId);
    }

    public void complete(Long id) {
        repairRequestDao.complete(id);
        log("完成维修", "报修管理", "完成维修, 报修ID: " + id);
        logger.info("完成维修, 报修ID: {}", id);
    }

    public int countByStatus(String status) {
        return repairRequestDao.countByStatus(status);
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
