# MealBox frontend

The MealBox frontend uses React, TypeScript, Vite, and Tailwind CSS.

## Requirements

- Node.js 24 LTS
- npm

## Development

From this directory, install dependencies and start the local server:

```sh
npm install
npm run dev
```

Create a production build with:

```sh
npm run build
```

The frontend currently requires no environment variables. Values exposed to browser code, including Vite variables prefixed with `VITE_`, are public and must never contain secrets.
