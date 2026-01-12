#!/usr/bin/env bash



function restart_all() {
  systemctl stop crond

  allServices=(
    kafka
    clickhouse
    aas-service
    sensor
  )

  let i=${#allServices[@]}-1
  while [ $i -ge 0 ]
  do
    /etc/init.d/${allServices[$i]} stop
    let i--
  done

  for serviceName in ${allServices[@]}
  do
  /etc/init.d/$serviceName start
  done

  systemctl start crond
}

export -f restart_all

# 使用su切换一下环境，让升级脚本启动的服务脚本的子进程不会被systemd-run杀死
su root -s /bin/bash -c "restart_all" >>/data/logs/sys_check.log 2>&1
