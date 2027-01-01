@echo off
for %%p in (EurekaServer ConfigServer Gateway GestionCapteurs GestionIrrigation) do (
  echo === %%p ===
  pushd %%p
  call mvnw.cmd package -DskipTests || (popd & exit /b 1)
  popd
)
echo === irrigation-front ===
pushd irrigation-front
call npm run build || (popd & exit /b 1)
popd
echo Tout est construit.