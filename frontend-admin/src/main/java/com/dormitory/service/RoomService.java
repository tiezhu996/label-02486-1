package com.dormitory.service;

import com.dormitory.dao.OperationLogDao;
import com.dormitory.dao.RoomDao;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.Room;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class RoomService {

    private static final Logger logger = LoggerFactory.getLogger(RoomService.class);

    private final RoomDao roomDao;
    private final OperationLogDao operationLogDao;

    public RoomService() {
        this.roomDao = new RoomDao();
        this.operationLogDao = new OperationLogDao();
    }

    public List<Room> findAll() {
        return roomDao.findAll();
    }

    public List<Room> findByBuildingId(Long buildingId) {
        return roomDao.findByBuildingId(buildingId);
    }

    public List<Room> findAvailable() {
        return roomDao.findAvailable();
    }

    public Room findById(Long id) {
        return roomDao.findById(id);
    }

    public void save(Room room) {
        roomDao.save(room);
        log("新增房间", "房间管理", "新增房间: " + room.getRoomNumber());
        logger.info("新增房间: {}", room.getRoomNumber());
    }

    public void update(Room room) {
        roomDao.update(room);
        log("修改房间", "房间管理", "修改房间: " + room.getRoomNumber());
        logger.info("修改房间: {}", room.getRoomNumber());
    }

    public void delete(Long id) {
        roomDao.delete(id);
        log("删除房间", "房间管理", "删除房间ID: " + id);
        logger.info("删除房间ID: {}", id);
    }

    public int count() {
        return roomDao.count();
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
