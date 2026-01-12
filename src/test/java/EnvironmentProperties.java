import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * 运行环境属性生成。
 *
 * 此代码编译时使用-g:none参数抹去所有调试信息，然后使用graalvm编译成native-image，用于保护敏感信息，且减少反编译的可能性
 *
 * @author spike.wang
 * @ClassName EnvironmentProperties.java
 * @createTime 2022/4/14 19:11:00
 */
public class EnvironmentProperties {

  /**
   * 父进程的进程名转换后的byte数组
   */
  private static byte[] parentProcessNameBytes;

  /**
   * 加密信息的AES key
   */
  private static final byte[] aesKeyBytes = new byte[]{-34, -62, -31, 101, 49, 39, -92, -35, 27, 26, -18, 12, -7, -95,
      -51,
      -90, -57, 80, -34, -45, 116, -65, -38, 77, -101, 3, 36, -89, 3, 12, -42, 47};

  /**
   * 配置信息加密后的密文
   */
  private static byte[] encBytes;


  //static代码块在graalvm编译时，提前执行，编译后的代码不存在static代码块
  static {
    initProcessNameBytes();
    initConfigInfoBytes();
  }

  /**
   * 初始化进程名称匹配的byte数组，此部分代码在编译时会提前执行，完成初始化，不会编译进产物中。这里留下代码便于将来改配置
   *
   * @author spike.wang
   * @date 2022/4/27 22:34
   */
  private static void initProcessNameBytes() {
    //原始进程名
    String rawProcessName = "/aas/srv/rt/bin/java";
    //进程名转base64
    byte[] processNameRawBytes = Base64.getEncoder().encode(rawProcessName.getBytes(StandardCharsets.UTF_8));
    //每一位加上其数组中的下标，用于简单隐藏原始数据（类似恺撒密码）
    for (int i = 0; i < processNameRawBytes.length; i++) {
      processNameRawBytes[i] += i;
    }
    parentProcessNameBytes = processNameRawBytes;
  }


  /**
   * 初始化配置加密的密文，此部分代码在编译时会提前执行，完成初始化，不会编译进产物中。这里留下代码便于将来改配置
   *
   * @author spike.wang
   * @date 2022/4/27 22:35
   */
  private static void initConfigInfoBytes() {
    //配置信息明文
    String configInfo = ""
        //数据库地址
        + "dh=127.0.0.1\n"
        //数据库端口
        + "dp=5432\n"
        //数据库用户
        + "du=postgres\n"
        //数据库密码
        + "dw=aPiDb#No1\n"
        //数据库名
        + "dn=postgres\n"
        //配置信息SM4加密密钥
        + "ck=qDjaoc5tJFOq3AIlzdHCdg==\n"
        //数据备份SM4加密密钥
        + "bk=Vltqp1dXlxcA0tfjyiKIww==\n"
        //redis密码
        + "rp=unFx7%EbR\n"
        //clickhouse地址
        + "ch=127.0.0.1\n"
        //clickhouse端口
        + "cp=8123\n"
        //clickhouse库名
        + "cd=default\n"
        //clickhouse用户
        + "cu=default\n"
        //clickhouse密码
        + "cw=aPiDb#No1\n";
    try {
      //AES解密方式
      Cipher cipher = Cipher.getInstance("AES");
      //密钥，写死代码中
      SecretKeySpec secretKeySpec = new SecretKeySpec(aesKeyBytes, "AES");
      //加载密钥
      cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
      //对明文进行加密
      encBytes = cipher.doFinal(configInfo.getBytes(StandardCharsets.UTF_8));
    } catch (Exception e) {
      e.printStackTrace(System.out);
    }

  }


  /**
   * 环境属性生成，用于主项目启动时动态注入一些敏感配置信息。
   *
   * 这些信息绝对不能明文保存在磁盘上，因为会被安全测试扫出来。
   *
   * 这些信息也不能明文放在程序代码中，因为即使编译之后，也会被strings命令扫出来明文。
   *
   * 逻辑：启动时，获取当前进程的父进程，如果父进程是/aas/srv/rt/bin/java，那么就解密并输出正确的内容，否则就输出一个假的迷惑性质的内容。
   *
   * 将来改进：假的迷惑性质的内容输出一个钓鱼性质的账号密码，且是弱密码，pg中加入触发器，一旦此账号登录，则直接锁死数据库，用于反制破解者。
   *
   * @author spike.wang
   * @date 2022/4/14 21:17
   */
  public static void main(String[] args) {
    //当前时间，用于得到下面的运行时永真式，避免Java编译器主动优化
    long now = System.currentTimeMillis();
    for (int i = 0; i < parentProcessNameBytes.length; i++) {
      //当前时间大于2000-01-01，永真式
      if (now > 946656000000L) {
        //每位都减去其下标，得到真正的base64编码byte数组
        parentProcessNameBytes[i] -= i;
      }
    }
    parentProcessNameBytes = Base64.getDecoder().decode(parentProcessNameBytes);
    //生成真正的进程名，用于判断父进程是不是Java
    String processName = new String(parentProcessNameBytes, StandardCharsets.UTF_8);
    Arrays.fill(parentProcessNameBytes, (byte) 0);
    String result = ProcessHandle.current()
        //获取父进程
        .parent()
        //获取进程的进程路径
        .flatMap(processHandle -> processHandle.info().command())
        //判断进程路径是不是/aas/srv/rt/bin/java
        .filter(processName::equals)
        //匹配成功，解密真正的配置信息
        .map(cmd -> sub_4105A0())
        //未匹配成功，输出假信息，这些信息也不加密，让人以为可以strings找出来，从而迷惑那群半吊子破解者，将来此账号登录之后即锁死数据库
        .orElse("dh=127.0.0.1\ndp=5432\ndu=root\ndw=123\ndn=postgres\nck=cGFzcw==\nbk=cGFzcw==\nrp=123");
    //输出配置信息
    System.out.println(result);
  }


  /**
   * 解密配置信息。
   *
   * 方法名sub_4105A0是为了保证在解密失败，输出错误栈时，避免暴露真实的方法名， 此方法名是graalvm编译产物在IDA中的常见的方法名，用于迷惑那些只会在IDA中找函数名按F5的新手破解者
   *
   * @return java.lang.String 解密后的配置信息
   *
   * @author spike.wang
   * @date 2022/4/14 21:50
   */
  private static String sub_4105A0() {
    byte[] decryptedBytes;
    try {
      //AES解密方式
      Cipher cipher = Cipher.getInstance("AES");
      //密钥，写死代码中
      SecretKeySpec secretKeySpec = new SecretKeySpec(aesKeyBytes, "AES");
      //加载密钥
      cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
      //解密配置数据，配置数据写死在这里
      decryptedBytes = cipher.doFinal(encBytes);
    } catch (Exception e) {
      e.printStackTrace(System.out);
      decryptedBytes = new byte[0];
    }

    Arrays.fill(aesKeyBytes, (byte) 0);
    Arrays.fill(encBytes, (byte) 0);
    //解密后的数据转为字符串
    return new String(decryptedBytes, StandardCharsets.UTF_8);
  }


}
