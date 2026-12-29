output "security_group_id" {
  value = aws_security_group.cloud_pc.id
}

output "persistent_volume_id" {
  value = aws_ebs_volume.persistent_data.id
}

output "instance_id" {
  value = length(aws_instance.windows_cloud_pc) > 0 ? aws_instance.windows_cloud_pc[0].id : null
}

output "private_ip" {
  value = length(aws_instance.windows_cloud_pc) > 0 ? aws_instance.windows_cloud_pc[0].private_ip : null
}
