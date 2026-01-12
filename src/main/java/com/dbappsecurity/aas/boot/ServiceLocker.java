package com.dbappsecurity.aas.boot;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RuntimeUtil;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * 服务锁定工具，确保操作系统同一时间只可能有一个audit服务进程在执行
 *
 * @author spike.wang
 * @ClassName ServiceLocker.java
 * @createTime 2021/11/23 10:49:00
 */
public class ServiceLocker {


  /**
   * audit 的锁文件路径，依赖此文件来对服务上锁，保证一个操作系统中只能有一个audit服务进程启动。此文件内容为锁定成功的进程的pid
   */
  @SuppressWarnings("squid:S1075") //项目生产上只会运行在Linux中，所以只考虑Linux环境下的文件路径
  private static final String LOCK_FILE_PATH = "/var/run/aas-service.lock";

  /**
   * 系统定时检查的日志路径，当前服务发现重复启动时，往此日志文件中输出错误日志，以便后期排查问题
   */
  @SuppressWarnings("squid:S1075") //项目生产上只会运行在Linux中，所以只考虑Linux环境下的文件路径
  private static final String SYS_CHECK_LOG_PATH = "/data/logs/sys_check.log";

  /**
   * 锁定后的文件锁，一直保持着，永不垃圾回收，直到JVM退出时由操作系统释放
   */
  private static FileLock fileLock = null;


  private ServiceLocker() {
  }

  /**
   * 尝试对服务加锁，确保整个操作系统中只有一个audit服务在运行。如果加锁失败则抛出IllegalStateException，让服务不启动
   *
   * @throws IllegalStateException 当前系统中不止一个audit服务在运行，本服务不应该启动
   * @author spike.wang
   * @date 2021/11/23 10:58
   */
  public static void tryLock() {
    if (fileLock != null) {
      throw new IllegalStateException("服务锁定类已经锁定，不能再次锁定");
    }
    try {
      doLock();
    } catch (IOException ignored) {
      //出现IO异常直接忽略。IO异常则说明此系统无法读写目标文件，忽略此错误，尽量保证项目正常启动
    }
  }


  /**
   * 锁定文件锁，防止同时启动多个audit进程，此举保证系统中只有一个audit在执行
   *
   * @author spike.wang
   * @date 2021/11/22 22:32
   */
  private static void doLock() throws IOException {
    Path lockFile = Paths.get(LOCK_FILE_PATH);
    //此FileChannel永不关闭，因为关闭之后文件锁自动释放，无法达到服务锁定的效果。等JVM关闭后，一切资源都会自动释放
    @SuppressWarnings("squid:S2095")
    FileChannel fileChannel = FileChannel
        .open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE,
            StandardOpenOption.DSYNC);

    //整个文件上互斥锁，锁定文件的全部区域。整个操作系统中，整个文件只有一个进程能够拿到互斥锁，其他进程尝试锁定时都会失败
    fileLock = fileChannel.tryLock();

    if (fileLock == null) {
      //文件锁定失败，说明其他进程获取到了互斥锁，此时读取这个文件的内容，里面即为那个进程的pid
      ByteBuffer readBuffer = ByteBuffer.allocate(32);
      int readBytesLength = fileChannel.read(readBuffer, 0L);
      String lockFileContent;
      if (readBytesLength > 0) {
        lockFileContent = new String(readBuffer.array(), 0, readBuffer.position(), StandardCharsets.UTF_8);
      } else {
        lockFileContent = "<未知>";
      }
      String errorMessage = "另一个audit服务进程正在运行中，PID：" + lockFileContent;
      //写入系统日志，便于后期排查问题
      Files.writeString(Paths.get(SYS_CHECK_LOG_PATH),
          "[" + DateUtil.now() + "] " + errorMessage + "\n",
          StandardCharsets.UTF_8,
          StandardOpenOption.APPEND, StandardOpenOption.WRITE, StandardOpenOption.CREATE);

      throw new IllegalStateException(errorMessage);
    }

    //文件锁定成功，把当前进程的pid写入锁文件中
    int currentPid = RuntimeUtil.getPid();
    String pidString = Integer.toString(currentPid);
    ByteBuffer writeBuffer = ByteBuffer.wrap(pidString.getBytes(StandardCharsets.UTF_8));
    fileChannel.truncate(0L)
        .write(writeBuffer);

    //此文件锁永不主动解锁，JVM退出后操作系统自动解锁
  }


}
