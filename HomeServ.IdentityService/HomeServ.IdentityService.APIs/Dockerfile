FROM mcr.microsoft.com/dotnet/aspnet:8.0 AS base
WORKDIR /app
EXPOSE 8081

FROM mcr.microsoft.com/dotnet/sdk:8.0 AS build
ARG BUILD_CONFIGURATION=Release
WORKDIR /src

# Copy project files for restore
COPY ["HomeServ.IdentityService.APIs/HomeServ.IdentityService.APIs.csproj", "HomeServ.IdentityService.APIs/"]
COPY ["HomeServ.IdentityService.BLL/HomeServ.IdentityService.BLL.csproj", "HomeServ.IdentityService.BLL/"]
COPY ["HomeServ.IdentityService.DAL/HomeServ.IdentityService.DAL.csproj", "HomeServ.IdentityService.DAL/"]
RUN dotnet restore "HomeServ.IdentityService.APIs/HomeServ.IdentityService.APIs.csproj"

# Copy all source and build
COPY . .
WORKDIR "/src/HomeServ.IdentityService.APIs"
RUN dotnet build "HomeServ.IdentityService.APIs.csproj" -c $BUILD_CONFIGURATION -o /app/build

FROM build AS publish
ARG BUILD_CONFIGURATION=Release
RUN dotnet publish "HomeServ.IdentityService.APIs.csproj" -c $BUILD_CONFIGURATION -o /app/publish /p:UseAppHost=false

FROM base AS final
WORKDIR /app
COPY --from=publish /app/publish .
ENV ASPNETCORE_URLS=http://+:8081
ENTRYPOINT ["dotnet", "HomeServ.IdentityService.APIs.dll"]