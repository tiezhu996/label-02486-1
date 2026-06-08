package com.dormitory.service;

import com.dormitory.dao.HygieneInspectionDao;
import com.dormitory.dao.OperationLogDao;
import com.dormitory.entity.HygieneInspection;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class HygieneService {

    private static final Logger logger = LoggerFactory.getLogger(HygieneService.class);

    private final HygieneInspectionDao hygieneInspectionDao;
    private final OperationLogDao operationLogDao;

    public HygieneService() {
        this.hygieneInspectionDao = new HygieneInspectionDao();
        this.operationLogDao = new OperationLogDao();
    }

    public List<HygieneInspection> findAll() {
        return hygieneInspectionDao.findAll();
    }

    public List<HygieneInspection> findByRoomId(Long roomId) {
        return hygieneInspectionDao.findByRoomId(roomId);
    }

    public HygieneInspection findById(Long id) {
        return hygieneInspectionDao.findById(id);
    }

    public void save(HygieneInspection inspection) {
        hygieneInspectionDao.save(inspection);
        log("新增卫生检查", "卫生检查", "新增卫生检查记录, 房间ID: " + inspection.getRoomId());
        logger.info("新增卫生检查记录, 房间ID: {}", inspection.getRoomId());
    }

    public void update(HygieneInspection inspection) {
        hygieneInspectionDao.update(inspection);
        log("修改卫生检查", "卫生检查", "修改卫生检查记录ID: " + inspection.getId());
        logger.info("修改卫生检查记录ID: {}", inspection.getId());
    }

    public void delete(Long id) {
        hygieneInspectionDao.delete(id);
        log("删除卫生检查", "卫生检查", "删除卫生检查记录ID: " + id);
        logger.info("删除卫生检查记录ID: {}", id);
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
