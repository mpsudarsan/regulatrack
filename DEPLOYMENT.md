# RegulaTrack — AWS EC2 Production Deployment Guide

A step-by-step production deployment guide for hosting the **RegulaTrack Financial Transaction Monitoring & Regulatory Compliance Platform** on AWS EC2 using Docker Compose.

---

## 📋 Architecture Overview
* **Virtual Server:** AWS EC2 (Ubuntu 22.04 LTS, Free-Tier eligible `t2.micro` or `t3.micro`).
* **Containerized Stack:**
  * **Frontend:** Nginx Alpine serving React production build & reverse-proxying `/api` traffic on **port 80**.
  * **Backend:** Spring Boot 3 + Java 17 runtime on internal network **port 8080**.
  * **Database:** MySQL 8 with persistent volume on internal network **port 3306**.
* **Security Principle:** Only Port 22 (SSH) and Port 80 (HTTP) are exposed. Neither MySQL (3306) nor Spring Boot (8080) is opened to the public internet.

---

## Step 1: Launch an AWS EC2 Instance
1. Log in to the [AWS Management Console](https://aws.amazon.com/console/) and navigate to the **EC2 Dashboard**.
2. Click **Launch Instance**:
   * **Name:** `regulatrack-production`
   * **AMI (OS):** `Ubuntu Server 22.04 LTS (HVM), SSD Volume Type` (64-bit x86).
   * **Instance Type:** `t2.micro` (or `t3.micro`) — Free Tier eligible (1 vCPU, 1 GB RAM).
   * **Key Pair:** Click **Create new key pair**:
     * Name: `regulatrack-key`
     * Key pair type: `RSA`
     * Private key file format: `.pem` (for OpenSSH)
     * Download and save `regulatrack-key.pem` safely on your computer.
   * **Storage:** Increase the default root EBS volume from 8 GB to **20 GB (gp3)**.

---

## Step 2: Configure Security Group Inbound Rules
Under **Network Settings** in the launch wizard:
1. Select **Create security group**.
2. Configure **Inbound Security Group Rules**:
   | Type | Protocol | Port Range | Source | Description |
   | :--- | :---: | :---: | :---: | :--- |
   | **SSH** | TCP | 22 | **My IP** (or custom safe CIDR) | Remote terminal access |
   | **HTTP** | TCP | 80 | **0.0.0.0/0** (Anywhere) | Public web traffic for platform |

> ⚠️ **CRITICAL SECURITY RULE:** Do NOT add rules for port `3306` (MySQL) or `8080` (Backend). The frontend Nginx container safely proxies backend requests internally within Docker's bridge network.

3. Click **Launch Instance**.

---

## Step 3: Connect to EC2 via SSH
1. Open PowerShell, Terminal, or Git Bash on your computer.
2. Navigate to the folder where you saved `regulatrack-key.pem`:
   ```bash
   # Set restrictive permissions (required on Linux / macOS / WSL)
   chmod 400 regulatrack-key.pem

   # SSH into your EC2 Ubuntu instance (replace with your actual EC2 Public IPv4)
   ssh -i regulatrack-key.pem ubuntu@<YOUR_EC2_PUBLIC_IP>
   ```

---

## Step 4: Add 2 GB Swap Space (Essential for Micro Instances)
Because `t2.micro` and `t3.micro` instances have only 1 GB of physical RAM, building the Maven jar and npm bundle requires a swap file to avoid Out-Of-Memory (OOM) errors:

```bash
# 1. Allocate a 2 GB swap file
sudo fallocate -l 2G /swapfile

# 2. Secure file permissions
sudo chmod 600 /swapfile

# 3. Mark the swap area and enable it
sudo mkswap /swapfile
sudo swapon /swapfile

# 4. Make swap permanent across reboots
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab

# 5. Verify swap is active
free -h
```

---

## Step 5: Install Docker, Docker Compose, and Git
Run the following script to install Docker Engine, the Compose plugin, and Git:

```bash
# Update package repositories
sudo apt-get update && sudo apt-get upgrade -y

# Install prerequisites
sudo apt-get install -y ca-certificates curl gnupg lsb-release git

# Add Docker's official GPG key
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# Set up the Docker stable repository
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# Install Docker Engine and Docker Compose plugin
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# Allow ubuntu user to execute docker commands without sudo
sudo usermod -aG docker ubuntu

# Apply user group change
newgrp docker

# Verify installations
docker --version
docker compose version
git --version
```

---

## Step 6: Clone Repository & Configure Environment Variables
```bash
# 1. Clone your GitHub repository
git clone https://github.com/<YOUR_GITHUB_USERNAME>/regulatrack.git
cd regulatrack

# 2. Copy the environment variables template
cp .env.example .env

# 3. Edit .env with your production credentials
nano .env
```
In `nano`, ensure your production database passwords and secrets are set:
```ini
DB_ROOT_PASSWORD=your_strong_root_password
DB_NAME=regulatrack_db
DB_USER=regulatrack_user
DB_PASSWORD=your_strong_user_password
JWT_SECRET=dGhpc0lzQVZlcnlTZWN1cmVTZWNyZXRLZXlGb3JSZWd1bGFUcmFja1BsYXRmb3JtMjAyNg==
JWT_EXPIRATION_MS=86400000
AWS_S3_ENABLED=false
```
Press `CTRL + O`, then `Enter` to save, and `CTRL + X` to exit `nano`.

---

## Step 7: Build and Start Containers
```bash
# Start all 3 services in detached mode with build
docker compose up -d --build
```
Docker will automatically:
1. Compile the Java 17 Spring Boot application via Maven multi-stage build.
2. Build the React single-page app via Vite and bundle it into Nginx.
3. Launch MySQL 8, initialize the database, and wait for the healthcheck before starting the backend.

---

## Step 8: Verify Deployment in Browser
Open your browser and navigate to:
```
http://<YOUR_EC2_PUBLIC_IP>
```
Test the 3 seeded role accounts:
* **Branch Officer:** `branch` / `branch123`
* **Compliance Officer:** `officer` / `officer123`
* **Administrator:** `admin` / `admin123`

---

## Step 9: Maintenance & Zero-Downtime Updates
You can use the included `deploy.sh` script or standard Docker Compose commands:

```bash
# Check container status
docker compose ps

# View live backend logs
docker compose logs -f backend

# View live frontend/nginx logs
docker compose logs -f frontend

# Stop containers
docker compose down

# Fast updates when you push code changes to GitHub:
chmod +x deploy.sh
./deploy.sh
```

---

## Step 10: AWS Cost Management & Safety
1. **Set an AWS Billing Alert:** In the AWS Billing Dashboard, enable **Receive Billing Alerts** with a $1.00 threshold to prevent unexpected charges.
2. **Stop Instance When Idle:** If you are using the instance only for interviews or demos, go to EC2 Console -> Select Instance -> **Instance state** -> **Stop instance** when not in use. When restarted, a new public IP is assigned unless you allocate an Elastic IP.
