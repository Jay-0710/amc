# LocalBiz SaaS Platform — Environment Configuration Reference

## 1. Spring Boot Backend Properties

Configurations are defined in `amc-service/src/main/resources/application.properties` and can be overridden via environment variables or command-line parameters.

### 1.1 Server & Context
| Property | Environment Variable | Default Value | Description |
|---|---|---|---|
| `server.port` | `SERVER_PORT` | `8080` | Port for Spring Boot REST API |
| `server.servlet.context-path` | `CONTEXT_PATH` | `/` | Application servlet context path |
| `server.servlet.session.timeout` | `SESSION_TIMEOUT` | `30m` | Session duration for `JSESSIONID` |
| `server.servlet.session.cookie.http-only` | `COOKIE_HTTP_ONLY` | `true` | Prevent client JS cookie access |
| `server.servlet.session.cookie.same-site` | `COOKIE_SAME_SITE` | `Lax` | Cross-site cookie attribute |

### 1.2 MongoDB Database
| Property | Environment Variable | Default Value | Description |
|---|---|---|---|
| `spring.data.mongodb.uri` | `MONGODB_URI` | `mongodb://localhost:27017/amc_reminder` | MongoDB connection URI |
| `spring.data.mongodb.auto-index-creation` | `MONGO_AUTO_INDEX` | `true` | Auto-create indexes on entity scan |

### 1.3 Super Admin Default Credentials
| Property | Environment Variable | Default Value | Description |
|---|---|---|---|
| `app.superadmin.email` | `SUPERADMIN_EMAIL` | `superadmin@localbiz.io` | Seed platform root admin email |
| `app.superadmin.password` | `SUPERADMIN_PASSWORD` | `SuperAdmin123!` | Seed platform root admin password |

### 1.4 Logging
| Property | Environment Variable | Default Value | Description |
|---|---|---|---|
| `logging.level.root` | `LOG_LEVEL_ROOT` | `INFO` | Root logger level |
| `logging.level.in.amcreminder` | `LOG_LEVEL_APP` | `DEBUG` | Application logger level |

---

## 2. Frontend Configuration (`frontend/`)

### 2.1 Vite Configuration (`vite.config.js`)
- Development Dev Server Port: `3000`
- API Proxy: `/v1` requests proxied to `http://localhost:8080` with `changeOrigin: true`.

### 2.2 Production Build Output
- Build Command: `npm run build`
- Target Directory: `frontend/dist/`
- Assets bundled with content-hashed filenames and minified CSS/JS.
