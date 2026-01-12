#!/usr/bin/env bash

# 应用名称，用于确定密钥目录的根目录
[[ -n "$APPNAME" ]] && APPNAME="aas"

# 策略包解密密钥路径
KEY_FILE="/$APPNAME/product/key/policy_decrypt.key"

# 检查是否输入了文件路径
if [ "$#" -ne 1 ]; then
    echo "用法：$0 <策略包路径>" >&2
    exit 1
fi

if ! [ -f $KEY_FILE ]; then
  echo "解密密钥缺失，无法解密" >&2
  exit 1
fi

# 策略包文件路径
pkg_name="$1"

# 解密文件，成功之后替换原来的文件
smenc -d -k "$KEY_FILE" -i "${pkg_name}" -o "${pkg_name}.tmp" && \mv -f "${pkg_name}.tmp" "${pkg_name}"


