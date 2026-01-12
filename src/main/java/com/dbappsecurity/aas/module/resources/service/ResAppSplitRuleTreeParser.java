package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 应用拆分规则表达式树结构解析器
 *
 * @author stream.shen
 * @ClassName ResAppSplitRuleTreeParser.java
 * @createTime 2025/7/8 19:40:00
 */
public class ResAppSplitRuleTreeParser {
  /**
   * 解析API表达式为树形结构
   *
   * @param apiExpression API表达式，如: /api/user/[a,b,c]/info/[x,y,z]
   * @return 树形结构列表
   */
  public static List<Tree<String>> parseApiExpressionToTree(String apiExpression) {
    if (CharSequenceUtil.isBlank(apiExpression)) {
      return Collections.emptyList();
    }

    // 创建TreeNode集合
    List<TreeNode<String>> nodeList = new ArrayList<>();

    // 根节点
    String rootId = "root";
    TreeNode<String> rootNode = new TreeNode<>(rootId, null, "root", 0);
    nodeList.add(rootNode);

    // 去除前缀/后 按/分割路径
    List<String> segments = CharSequenceUtil.split(CharSequenceUtil.removePrefix(apiExpression,"/"),"/");
    String currentParentId = rootId;

    int segmentsDeep = segments.size();
    for (int level = 0; level < segmentsDeep; level++) {
      String segment = segments.get(level);

      // 检查是否为数组格式 [a,b,c]
      if (segment.startsWith("[") && segment.endsWith("]")) {
        // 解析数组内容
        String arrayContent = CharSequenceUtil.sub(segment,1, segment.length() - 1);
        List<String> arrayElements = CollectionUtil.distinct(CharSequenceUtil.split(arrayContent,","));

        // 为每个数组元素创建节点
        List<String> currentLevelNodeIds = new ArrayList<>();

        for (String element : arrayElements) {
          String elementId = IdUtil.fastSimpleUUID();
          TreeNode<String> elementNode = new TreeNode<>(elementId, currentParentId,
              element, level);
          nodeList.add(elementNode);
          currentLevelNodeIds.add(elementId);
        }

        // 如果还有后续路径，需要为每个数组元素添加后续路径
        if (level < segmentsDeep - 1) {
          String remainingPath = CollectionUtil.join(CollectionUtil.sub(segments,level + 1, segmentsDeep),"/");

          // 为每个数组元素添加后续路径
          for (String nodeId : currentLevelNodeIds) {
            addRemainingPath(nodeList, nodeId, remainingPath, level + 1);
          }
        }

        // 数组处理完毕，跳出循环
        break;

      } else {
        // 普通路径段
        String nodeId = IdUtil.fastSimpleUUID();
        TreeNode<String> node = new TreeNode<>(nodeId, currentParentId, segment, level);
        nodeList.add(node);
        currentParentId = nodeId;
      }
    }

    // 构建树形结构
    return TreeUtil.build(nodeList, rootId);
  }

  /**
   * 递归添加剩余路径
   */
  private static void addRemainingPath(List<TreeNode<String>> nodeList, String parentId,
      String remainingPath, int startWeight) {

    List<String> segments = CharSequenceUtil.split(remainingPath,"/");
    String currentParentId = parentId;

    int segmentsDeep = segments.size();
    for (int level = 0; level < segmentsDeep; level++) {
      String segment = segments.get(level);

      if (segment.startsWith("[") && segment.endsWith("]")) {
        // 处理数组
        String arrayContent = CharSequenceUtil.sub(segment,1,segment.length() - 1);
        List<String> arrayElements = CollectionUtil.distinct(CharSequenceUtil.split(arrayContent,","));

        List<String> currentLevelNodeIds = new ArrayList<>();
        for (String element : arrayElements) {
          String elementId = IdUtil.fastSimpleUUID();
          TreeNode<String> elementNode = new TreeNode<>(elementId, currentParentId,
              element.trim(), startWeight + level);
          nodeList.add(elementNode);
          currentLevelNodeIds.add(elementId);
        }

        // 如果还有后续路径
        if (level < segmentsDeep - 1) {
          String nextRemainingPath = CollectionUtil.join(CollectionUtil.sub(segments,level + 1, segmentsDeep),"/");
          for (String nodeId : currentLevelNodeIds) {
            addRemainingPath(nodeList, nodeId, nextRemainingPath, startWeight + level + 1);
          }
        }
        break;

      } else {
        // 普通路径段
        String nodeId = IdUtil.fastSimpleUUID();
        TreeNode<String> node = new TreeNode<>(nodeId, currentParentId, segment, startWeight + level);
        nodeList.add(node);
        currentParentId = nodeId;
      }
    }
  }

  /**
   * 从树形结构递归生成URL前缀
   */
  private static void generateUrlPrefixesFromTree(Tree<String> tree, String currentPath, List<String> urlPrefixes) {
    String nodeName = tree.getName().toString();

    // 跳过根节点
    if (!"root".equals(nodeName)) {
      currentPath = currentPath + "/" + nodeName;
    }

    // 如果是叶子节点，添加到结果集
    if (CollectionUtil.isEmpty(tree.getChildren())) {
      if (CharSequenceUtil.isNotBlank(currentPath)) {
        urlPrefixes.add(currentPath);
      }
    } else {
      // 递归处理子节点
      for (Tree<String> child : tree.getChildren()) {
        generateUrlPrefixesFromTree(child, currentPath, urlPrefixes);
      }
    }
  }

  /**
   * 解析应用拆分规则表达式，生成需要拆分出来的全量URL前缀集合
   *
   * @param appSplitRuleCondition	应用拆分规则表达式
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2025/7/8 19:10
   */
  public static List<String> generateAllUrlPrefixFromAppSplitRuleCondition(String appSplitRuleCondition) {
    List<String> urlPrefixes = new ArrayList<>();

    // 使用TreeUtil解析API表达式
    List<Tree<String>> trees = ResAppSplitRuleTreeParser.parseApiExpressionToTree(appSplitRuleCondition);

    // 遍历树形结构，生成所有可能的URL前缀
    for (Tree<String> tree : trees) {
      generateUrlPrefixesFromTree(tree, "", urlPrefixes);
    }

    return urlPrefixes;
  }

  /**
   * 打印树形结构（用于调试）
   */
  public static void printTree(List<Tree<String>> trees, int level) {
    for (Tree<String> tree : trees) {
      // 打印缩进
      for (int i = 0; i < level; i++) {
        System.out.print("  ");
      }
      System.out.println("├─ (" + tree.getName() + ") (ID: " + tree.getId() + ")");

      // 递归打印子节点
      if (CollUtil.isNotEmpty(tree.getChildren())) {
        printTree(tree.getChildren(), level + 1);
      }
    }
  }

  /**
   * 测试方法
   */
  public static void main(String[] args) {
    // 测试API表达式
    String apiExpression = "//";
    // String apiExpression = "/api/info/[a,a,b]/today";
    // String apiExpression = "/[a,b,c,,, ]/info/[a,b]/ //";
    // String apiExpression = "/[a,b,c]/info// /[x,y,z]/ ////";
    // String apiExpression = "///[x,y,z]";

    CharSequenceUtil.split(apiExpression,"/");

    System.out.println("解析API表达式: " + apiExpression);
    System.out.println("生成的树形结构:");

    List<Tree<String>> trees = parseApiExpressionToTree(apiExpression);
    printTree(trees, 0);

    generateAllUrlPrefixFromAppSplitRuleCondition(apiExpression).stream().forEach(System.out::println);

  }
}
