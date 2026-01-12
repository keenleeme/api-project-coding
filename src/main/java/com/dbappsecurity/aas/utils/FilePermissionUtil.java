package com.dbappsecurity.aas.utils;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 文件权限工具
 *
 * @author spike.wang
 * @ClassName FilePermissionUtil.java
 * @createTime 2023/9/5 19:27:00
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FilePermissionUtil {


  /**
   * 给当前路径以及所有父路径增加权限
   *
   * @param path        目标路径
   * @param permissions 要增加的权限
   *
   * @author spike.wang
   * @date 2023/9/19 11:37
   * @see #addPermissionsWithChildren
   */
  public static void addPermissionsWithParents(Path path, PosixFilePermission... permissions) throws IOException {
    for (Path currentPath = path;
        currentPath != null && (!"/".equals(currentPath.toString()));
        currentPath = currentPath.getParent()) {
      addPathPermissions(currentPath, permissions);
    }
  }

  /**
   * 给当前路径以及所有的子路径（包括文件）增加权限
   *
   * @param path        目标路径
   * @param permissions 要增加的权限
   *
   * @author spike.wang
   * @date 2023/9/19 11:37
   * @see #addPermissionsWithParents
   */
  public static void addPermissionsWithChildren(Path path, PosixFilePermission... permissions) throws IOException {
    Files.walkFileTree(path, new SimpleFileVisitor<>() {
      @Override
      public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
        addPathPermissions(dir, permissions);

        return super.preVisitDirectory(dir, attrs);
      }

      @Override
      public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
        addPathPermissions(file, permissions);

        return super.visitFile(file, attrs);
      }
    });
  }

  /**
   * 给此路径增加权限
   *
   * @param path        目标路径
   * @param permissions 要增加的权限
   *
   * @author spike.wang
   * @date 2023/9/19 11:52
   */
  public static void addPathPermissions(Path path, PosixFilePermission... permissions) throws IOException {
    Set<PosixFilePermission> pathPermissions = Files.getPosixFilePermissions(path);
    //权限是否被更改过。为了避免不必要的IO，只有权限被修改过才会写入文件
    boolean permissionUpdated = false;
    for (PosixFilePermission permission : permissions) {
      boolean added = pathPermissions.add(permission);
      permissionUpdated |= added;
    }

    if (permissionUpdated) {
      Files.setPosixFilePermissions(path, pathPermissions);
    }
  }


}
