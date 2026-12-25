# java
practice repo
employeeapp:
git commit success.
git checkout success!!
jenkins build test success (maven).
package success (creates a jar file)
Docker Build success!!
Docker push success!! (image push to docker hub).
Kubec deploy success!
kubic verify success.

=> To automate the jenkins deploy:
Git should communicate with the jenkins, as we are using local jenkins it will be able to communicate with it.
For that we have setup a webhook in git.
and used Cloudflare Tunnel it will create a HTTPS URL and will helps git to communicate with the Jenkins.
//////////////////////
Cloudflare URL in webhook like:
https://YOUR-NEW-TUNNEL.trycloudflare.com/github-webhook/
and Cloudflare tunnel should be in running state!