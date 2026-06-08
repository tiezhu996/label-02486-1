package com.dormitory.service;

import com.dormitory.dao.NightCheckDao;
import com.dormitory.dao.OperationLogDao;
import com.dormitory.entity.NightCheck;
import com.dormitory.entity.NightCheckDetail;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class NightCheckService {

    private static final Logger logger = LoggerFactory.getLogger(NightCheckService.class);

    private final NightCheckDao nightCheckDao;
    private final OperationLogDao operationLogDao;

    public NightCheckService() {
        this.nightCheckDao = new NightCheckDao();
        this.operationLogDao = new OperationLogDao();
    }

    public List<NightCheck> findAll() {
        return nightCheckDao.findAll();
    }

    public NightCheck findById(Long id) {
        return nightCheckDao.findById(id);
    }

    public void save(NightCheck check, List<NightCheckDetail> details) {
        Long checkId = nightCheckDao.save(check);
        if (details != null && !details.isEmpty()) {
            for (NightCheckDetail detail : details) {
                detail.setNightCheckId(checkId);
            }
            nightCheckDao.saveDetails(details);
        }
        log("新增查寝", "查寝管理", "新增查寝记录ID: " + checkId);
        logger.info("新增查寝记录ID: {}", checkId);
    }

    public List<NightCheckDetail> findDetailsByCheckId(Long checkId) {
        return nightCheckDao.findDetailsByCheckId(checkId);
    }

    public int countAbsentByCheckId(Long checkId) {
        return nightCheckDao.countAbsentByCheckId(checkId);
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
