package com.dormitory.service;

import com.dormitory.dao.BuildingDao;
import com.dormitory.dao.OperationLogDao;
import com.dormitory.entity.Building;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class BuildingService {

    private static final Logger logger = LoggerFactory.getLogger(BuildingService.class);

    private final BuildingDao buildingDao;
    private final OperationLogDao operationLogDao;

    public BuildingService() {
        this.buildingDao = new BuildingDao();
        this.operationLogDao = new OperationLogDao();
    }

    public List<Building> findAll() {
        return buildingDao.findAll();
    }

    public Building findById(Long id) {
        return buildingDao.findById(id);
    }

    public void save(Building building) {
        buildingDao.save(building);
        log("新增楼栋", "楼栋管理", "新增楼栋: " + building.getName());
        logger.info("新增楼栋: {}", building.getName());
    }

    public void update(Building building) {
        buildingDao.update(building);
        log("修改楼栋", "楼栋管理", "修改楼栋: " + building.getName());
        logger.info("修改楼栋: {}", building.getName());
    }

    public void delete(Long id) {
        buildingDao.delete(id);
        log("删除楼栋", "楼栋管理", "删除楼栋ID: " + id);
        logger.info("删除楼栋ID: {}", id);
    }

    public int count() {
        return buildingDao.count();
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
