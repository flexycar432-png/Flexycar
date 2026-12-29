variable "aws_region" {
  type        = string
  description = "AWS region (e.g. us-east-1, ap-south-1)"
  default     = "ap-south-1"
}

variable "vpc_id" {
  type        = string
  description = "Target AWS VPC ID"
}

variable "subnet_id" {
  type        = string
  description = "Target subnet ID inside the VPC"
}

variable "availability_zone" {
  type        = string
  description = "AZ matching subnet_id (e.g. ap-south-1a)"
}

variable "allowed_client_cidr" {
  type        = string
  description = "Your trusted IP/32 or VPN CIDR (e.g. 203.0.113.10/32). Do NOT use 0.0.0.0/0."
}

variable "windows_ami_id" {
  type        = string
  description = "Your licensed Windows 10/11 BYOL AMI or AWS License-Included Windows Server AMI ID"
  default     = ""
}

variable "key_pair_name" {
  type        = string
  description = "Existing EC2 Key Pair name for decrypting initial Administrator password"
}

variable "instance_type" {
  type        = string
  description = "GPU instance type (e.g. g4dn.xlarge with NVIDIA T4)"
  default     = "g4dn.xlarge"
}

variable "instance_name" {
  type    = string
  default = "PlayVerse-Windows-Cloud-PC"
}

variable "windows_version_tag" {
  type    = string
  default = "windows_11"
}

variable "remote_protocol" {
  type    = string
  default = "moonlight"
}

variable "root_volume_gb" {
  type    = number
  default = 120
}

variable "data_volume_gb" {
  type    = number
  default = 200
}

variable "reported_ram_gb" {
  type    = number
  default = 16
}
