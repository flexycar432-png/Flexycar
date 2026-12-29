terraform {
  required_version = ">= 1.5.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.60"
    }
  }
}

provider "aws" {
  region = var.aws_region
}

# Restrict remote desktop / streaming strictly to your VPN/Tailscale or trusted /32 CIDR.
# Never expose TCP 3389 (RDP) to 0.0.0.0/0.
resource "aws_security_group" "cloud_pc" {
  name        = "playverse-cloud-pc-sg"
  description = "Restricted remote access for licensed Windows 10/11 Cloud PC"
  vpc_id      = var.vpc_id

  ingress {
    description = "Microsoft RDP (trusted CIDR or Tailscale subnet only)"
    from_port   = 3389
    to_port     = 3389
    protocol    = "tcp"
    cidr_blocks = [var.allowed_client_cidr]
  }

  ingress {
    description = "NICE DCV QUIC/HTTPS streaming (trusted CIDR only)"
    from_port   = 8443
    to_port     = 8443
    protocol    = "tcp"
    cidr_blocks = [var.allowed_client_cidr]
  }

  ingress {
    description = "Sunshine / Moonlight control & HTTPS (trusted CIDR only)"
    from_port   = 47984
    to_port     = 47990
    protocol    = "tcp"
    cidr_blocks = [var.allowed_client_cidr]
  }

  ingress {
    description = "Sunshine / Moonlight video/audio UDP (trusted CIDR only)"
    from_port   = 47998
    to_port     = 48010
    protocol    = "udp"
    cidr_blocks = [var.allowed_client_cidr]
  }

  egress {
    description = "Allow outbound updates, Steam, Winget, and HTTPS"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name             = "playverse-cloud-pc-sg"
    PlayVerseManaged = "true"
  }
}

# Persistent encrypted SSD volume — survives stop/start and instance replacement
resource "aws_ebs_volume" "persistent_data" {
  availability_zone = var.availability_zone
  size              = var.data_volume_gb
  type              = "gp3"
  encrypted         = true

  tags = {
    Name             = "playverse-cloud-pc-persistent-data"
    PlayVerseManaged = "true"
  }
}

# Optional GPU Windows EC2 instance (only created when ami_id is supplied)
resource "aws_instance" "windows_cloud_pc" {
  count                  = var.windows_ami_id != "" ? 1 : 0
  ami                    = var.windows_ami_id
  instance_type          = var.instance_type
  subnet_id              = var.subnet_id
  key_name               = var.key_pair_name
  vpc_security_group_ids = [aws_security_group.cloud_pc.id]

  root_block_device {
    volume_size           = var.root_volume_gb
    volume_type           = "gp3"
    encrypted             = true
    delete_on_termination = false
  }

  metadata_options {
    http_tokens = "required"
  }

  tags = {
    Name                   = var.instance_name
    PlayVerseManaged       = "true"
    PlayVerseWindows       = var.windows_version_tag
    PlayVerseProtocol      = var.remote_protocol
    PlayVerseRamGb         = tostring(var.reported_ram_gb)
    PlayVerseStorageGb     = tostring(var.root_volume_gb + var.data_volume_gb)
    PlayVerseBandwidthMbps = "100"
  }
}

resource "aws_volume_attachment" "attach_data" {
  count       = var.windows_ami_id != "" ? 1 : 0
  device_name = "xvdf"
  volume_id   = aws_ebs_volume.persistent_data.id
  instance_id = aws_instance.windows_cloud_pc[0].id
}
