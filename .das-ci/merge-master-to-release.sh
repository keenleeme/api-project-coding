#!/usr/bin/env bash
set -euo pipefail

remote="origin"

git_remote_url=$(git config --get "remote.${remote}.url")
auth_git_remote_url="${git_remote_url/http:\/\//http://${GIT_TOKEN_NAME}:${GIT_TOKEN_VALUE}@}"

git remote set-url "${remote}" "${auth_git_remote_url}"

# 如果是浅克隆（存在 .git/shallow 文件），补全仓库
git fetch --unshallow "${remote}"

project_version=$(mvn org.apache.maven.plugins:maven-help-plugin:3.5.1:evaluate -Dexpression=project.version -q -DforceStdout)

if [[ -z "${project_version}" ]]; then
  echo "无法从 pom.xml 中解析版本号"
  exit 1
fi

echo "pom.xml中的版本: ${project_version}"

current_branch=${PIPELINE_BRANCH}
echo "当前分支: ${current_branch}"

echo "更新当前分支 ${current_branch} 到远端最新提交"
git pull --rebase "${remote}" "${current_branch}"
git checkout -b "${current_branch}" "${remote}/${current_branch}"

release_branch="release/${project_version}"

echo "目标远端分支: ${remote}/${release_branch}"

if git ls-remote --exit-code --heads "${remote}" "${release_branch}" >/dev/null 2>&1; then
  echo "远端分支 ${remote}/${release_branch} 存在，准备合并当前分支到该分支"
else
  echo "远端分支 ${remote}/${release_branch} 不存在，脚本结束"
  exit 0
fi

git fetch "${remote}" "${release_branch}"

git checkout -b "${release_branch}" "${remote}/${release_branch}"

# 计算本次要合并的提交列表（当前分支中相对于 release 分支新增的提交）
commit_list=$(git log --pretty="format:%h  %s" "${release_branch}..${current_branch}")

if [[ -n "${commit_list}" ]]; then
  merge_commit_list_message=$'【包含提交】\n'"${commit_list}"
else
  merge_commit_list_message=$'无新增提交'
fi

current_branch_last_commit_timestamp=$(git log -1 --format=%ct "${current_branch}")
current_timestamp=$(date +%s)

if [[ "${current_timestamp}" -le "${current_branch_last_commit_timestamp}" ]]; then
  merge_commit_timestamp=$((current_branch_last_commit_timestamp + 1))
  echo "最后一次提交时间大于当前系统时间，修改本次 merge 时间"
else
  merge_commit_timestamp=${current_timestamp}
fi

echo "将分支 ${current_branch} 合并到 ${release_branch}"
GIT_AUTHOR_DATE="@${merge_commit_timestamp}" GIT_COMMITTER_DATE="@${merge_commit_timestamp}" git merge --no-ff \
  -m "[${GIT_TOKEN_NAME}] Merge branch ${current_branch} into ${release_branch}" \
  -m "${merge_commit_list_message}" \
  -m "${build_extra_message}" \
  "${current_branch}"

echo "推送到远端 ${remote}/${release_branch}"
git push "${remote}" "${release_branch}"

echo "推送结束"
