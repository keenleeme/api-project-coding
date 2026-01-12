#!/usr/bin/env bash

net_if_name="$1"
max_block_size="$2"
max_time_second="$3"
pcap_path="$4"
pcap_name="$5"
filter_expression="$6"


function run_tcpdump() {
    # 开启subshell防止 ulimit 传播
    (
    ulimit -f "${max_block_size}"
    timeout --signal=SIGTERM "${max_time_second}" \
      tcpdump -i "${net_if_name}" -W 1 -w "${pcap_path}/${pcap_name}" "${filter_expression}"
    )
}

chown tcpdump:tcpdump "${pcap_path}"
run_tcpdump

