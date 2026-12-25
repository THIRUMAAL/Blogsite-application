# AWS deployment plan

This follows the use case’s frontend path: S3 stores the build, an EC2-hosted Nginx serves it, and Route 53 provides the domain. Put an Application Load Balancer in front of EC2 so HTTPS terminates with an ACM certificate. Keep the instance private behind the load balancer and let its instance role read only the release prefix in S3. The S3 JavaScript assets use immutable cache headers; `index.html` uses no-cache so each release can pick up its new asset names.

## Inputs needed before provisioning

- AWS account and region
- A domain and Route 53 hosted zone (or permission to register a domain)
- A monthly spend ceiling for the EC2 instance, load balancer, S3, Route 53, and data transfer
- The public HTTPS API base URL

Provisioning has not been run. Creating the load balancer, EC2 instance, and DNS records can incur ongoing charges. Do not place AWS access keys in this repository; use an AWS CLI profile for a manual deployment or GitHub Actions OIDC with a narrowly scoped IAM role.

## Build and upload

Build with the real HTTPS API URL:

```sh
VITE_API_BASE_URL=https://api.example.com/api/v1.0/blogsite npm run build
```

Upload the build under a versioned release prefix, then ask the EC2 instance’s Systems Manager agent to sync that release into Nginx’s web root. Give `index.html` a no-cache policy and hashed files under `assets/` a long immutable cache policy. Keep the current release prefix until the new release has been verified, so rollback stays possible.

Configure Nginx to serve the build with `try_files $uri /index.html;`. Configure the ALB HTTPS listener with an ACM certificate for the chosen hostname and point the Route 53 alias record at the ALB. Set the backend’s `APP_CORS_ALLOWED_ORIGINS` to that exact frontend origin, for example `https://blog.example.com`.

## Before opening the site publicly

The repository backend currently uses in-memory H2 and has no real authentication on its write endpoints. A public deployment needs persistent storage and proper authentication/authorization first; the current `User-Email` header is only an ownership hint, not an identity credential. The use case also asks for at least three API operations in cloud, so deploy and verify those APIs over HTTPS before connecting the frontend.
