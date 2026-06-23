Write-Host "Start"
cd $PSScriptRoot

$cmdOutput = git rev-parse --abbrev-ref HEAD

curl.exe -X POST https://jenkins.acmcloud.srv.allianz/job/acm_postdeployment_test/buildWithParameters --user $Env:JenkinsToken --data Repo=https://github.developer.allianz.io/azt-grl/azpdd-test-automation-vega --data Build_git_branch=$cmdOutput --data Arguments="-pl travel-party-mgmt -am -Dtest-ng-file=\`"allTests.xml\`" -Denvironment=qa"
Write-Host "Finished"