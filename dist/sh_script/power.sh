#!/usr/bin/env bash

source /etc/profile.d/aas_env.sh

# 向所有的shell登录会话发送广播消息，告诉所有人正在关机或重启
function broadcast_message() {
  wall -n <<< "
******************************************************************

        AAS is about to $1 at `date "+%Y-%m-%d %H:%M:%S"`
 System has been running `uptime -p`

******************************************************************
"
}

# 执行systemctl的关机或重启命令
function execute_cmd() {
  # 关机或重启时，会关闭服务，所以为了保证这条web接口能够正常返回，要后台运行后续操作
  # 这里使用systemd-run命令去执行后续操作，因为systemd-run会把命令执行输出写入到系统日志中，便于将来排查问题，而且能做到延迟运行等各种前置操作
  # 这里延迟1秒后执行，因为要等这条web接口调用正常返回且写入操作日志
  # 关机或重启时，先把大服务停止掉，让数据落盘，且完成清理、资源释放等操作，再真正执行关机重启命令
  # 这里使用systemctl poweroff和systemctl reboot，因为CentOS 7的标准关机和重启命令就是这些，poweroff和reboot命令只是为了兼容而做的软链
  # 而且systemctl poweroff和systemctl reboot能加入更丰富的参数去控制整个过程
  # 关机和重启时加入-i参数，目的是忽略约束锁，避免一些后台任务阻止系统关机
  # --no-wall参数不让关机重启时发出系统广播，因为当前脚本中已经手动发出了自定义的广播，无需重复发送
  systemd-run --on-active=1s --timer-property=AccuracySec=100ms sh -c "/etc/init.d/$APPNAME stop; systemctl $1 -i --no-wall"
}


case "$1" in
poweroff)
  broadcast_message "poweroff"
  execute_cmd "poweroff"
  ;;
reboot)
  broadcast_message "reboot"
  execute_cmd "reboot"
  ;;
*)
  echo "Usage: $0 {poweroff|reboot}"
  exit 0
  ;;
esac