package com.dormitory.service;

import com.dormitory.dao.OperationLogDao;
import com.dormitory.dao.RoomDao;
import com.dormitory.dao.StudentDao;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.Student;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;
import com.dormitory.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentDao studentDao;
    private final RoomDao roomDao;
    private final OperationLogDao operationLogDao;

    public StudentService() {
        this.studentDao = new StudentDao();
        this.roomDao = new RoomDao();
        this.operationLogDao = new OperationLogDao();
    }

    public List<Student> findAll() {
        return studentDao.findAll();
    }

    public List<Student> search(String keyword) {
        return studentDao.search(keyword);
    }

    public Student findById(Long id) {
        return studentDao.findById(id);
    }

    public Student findByUserId(Long userId) {
        return studentDao.findByUserId(userId);
    }

    public void save(Student student) {
        ValidationUtil.requireNonEmpty(student.getName(), "学生姓名");
        if (!ValidationUtil.isValidStudentNo(student.getStudentNo())) {
            throw new IllegalArgumentException("学号不能为空且长度不少于4位");
        }
        if (!ValidationUtil.isEmpty(student.getPhone()) && !ValidationUtil.isValidPhone(student.getPhone())) {
            throw new IllegalArgumentException("手机号格式不正确，需为11位数字");
        }
        try {
            studentDao.save(student);
        } catch (RuntimeException e) {
            throw new RuntimeException(parseSaveError(e, student), e);
        }
        log("新增学生", "学生管理", "新增学生: " + student.getName() + ", 学号: " + student.getStudentNo());
        logger.info("新增学生: {}", student.getName());
    }

    public void update(Student student) {
        ValidationUtil.requireNonEmpty(student.getName(), "学生姓名");
        if (!ValidationUtil.isValidStudentNo(student.getStudentNo())) {
            throw new IllegalArgumentException("学号不能为空且长度不少于4位");
        }
        if (!ValidationUtil.isEmpty(student.getPhone()) && !ValidationUtil.isValidPhone(student.getPhone())) {
            throw new IllegalArgumentException("手机号格式不正确，需为11位数字");
        }
        try {
            studentDao.update(student);
        } catch (RuntimeException e) {
            throw new RuntimeException(parseSaveError(e, student), e);
        }
        log("修改学生", "学生管理", "修改学生: " + student.getName() + ", 学号: " + student.getStudentNo());
        logger.info("修改学生: {}", student.getName());
    }

    public void delete(Long id) {
        Student student = studentDao.findById(id);
        if (student != null && student.getRoomId() != null) {
            roomDao.decrementCount(student.getRoomId());
        }
        studentDao.delete(id);
        log("删除学生", "学生管理", "删除学生ID: " + id);
        logger.info("删除学生ID: {}", id);
    }

    public void assignRoom(Long studentId, Long roomId) {
        studentDao.updateRoomId(studentId, roomId);
        roomDao.incrementCount(roomId);
        log("分配宿舍", "学生管理", "学生ID: " + studentId + " 分配到房间ID: " + roomId);
        logger.info("学生ID: {} 分配到房间ID: {}", studentId, roomId);
    }

    public void removeFromRoom(Long studentId) {
        Student student = studentDao.findById(studentId);
        if (student != null && student.getRoomId() != null) {
            roomDao.decrementCount(student.getRoomId());
            studentDao.updateRoomId(studentId, null);
            log("退出宿舍", "学生管理", "学生ID: " + studentId + " 退出房间ID: " + student.getRoomId());
            logger.info("学生ID: {} 退出房间ID: {}", studentId, student.getRoomId());
        }
    }

    public List<Student> findByRoomId(Long roomId) {
        return studentDao.findByRoomId(roomId);
    }

    public int count() {
        return studentDao.count();
    }

    /**
     * 解析保存/更新学生时的数据库异常，返回用户友好的错误信息
     */
    private String parseSaveError(RuntimeException e, Student student) {
        String rootMsg = "";
        Throwable cause = e.getCause();
        while (cause != null) {
            if (cause.getMessage() != null) {
                rootMsg = cause.getMessage().toLowerCase();
            }
            cause = cause.getCause();
        }
        if (rootMsg.contains("duplicate") && rootMsg.contains("student_no")) {
            return "学号 \"" + student.getStudentNo() + "\" 已存在，请检查后重新输入";
        }
        if (rootMsg.contains("duplicate")) {
            return "数据重复，请检查学号等字段是否已存在";
        }
        if (rootMsg.contains("foreign key") || rootMsg.contains("cannot add or update a child row")) {
            if (rootMsg.contains("room_id")) {
                return "所选宿舍房间不存在，请重新选择";
            }
            if (rootMsg.contains("user_id")) {
                return "关联的用户账号不存在";
            }
            return "关联数据不存在，请检查所选宿舍等信息";
        }
        if (rootMsg.contains("data too long")) {
            return "输入内容过长，请缩短后重试";
        }
        if (rootMsg.contains("data truncat")) {
            return "输入内容格式不正确，请检查后重试";
        }
        // 兜底：返回原始异常信息
        return e.getMessage() != null ? e.getMessage() : "保存失败，请稍后重试";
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
