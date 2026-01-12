#!/bin/bash

app_path="/aas/srv"
service_path="/etc/init.d/"
excel_template_path="${app_path}/excel_template"
conf_template_path="${app_path}/conf_template"
aidsc_template_path="${app_path}/aidsc_template"
db_script_path="${app_path}/db_script"
sh_script_path="${app_path}/sh_script"
app_name="aas-service"
config_path="${app_path}/config"
log_path="/data/logs/aas-service"

function install_app() {
  # force stop old process
  pidFile="/var/run/${app_name}/${app_name}.pid"
  if [ -f $pidFile ]; then
    oldPid=$(cat $pidFile)
    kill -9 $oldPid > /dev/null 2>&1
  fi

  mkdir -p "${app_path}"

  # 删除现场可能存在的任何外部配置文件，避免出现配置冲突。产品初期不应该有很多外部配置
  rm -rf ${app_path}/application*

  mkdir -p "${excel_template_path}"

  mkdir -p "${conf_template_path}"

  mkdir -p "${aidsc_template_path}"

  # 删除可能存在的旧的数据库初始化文件，避免现场拿着旧的建表SQL文件去执行
  rm -rf "${db_script_path}"

  mkdir -p "${db_script_path}"

  mkdir -p "${sh_script_path}"

  # 删除现场可能存在的任何外部配置文件，避免出现配置冲突。产品初期不应该有很多外部配置
  rm -rf "${config_path}"

  mkdir -p "${config_path}"

  mkdir -p "${log_path}"

  # remove jar suffix
  cp -f "${app_name}.jar" "${app_path}/${app_name}"

  cp -f "${app_name}.conf" "${app_path}/${app_name}.conf"

  # excel template
  cp -rf excel_template/* $excel_template_path
  # config file template
  cp -rf conf_template/* $conf_template_path
  chmod -R 644 $conf_template_path/*
  # aidsc template
  cp -rf aidsc_template/* $aidsc_template_path
  # database init script
  cp -rf db_script/* $db_script_path
  # shell script
  cp -rf sh_script/* $sh_script_path
  chmod -R +x $sh_script_path/*
  # envp
  cp -f envp config.key $config_path/
  chmod +x $config_path/envp
}


install_app
