FROM node:20-alpine

WORKDIR /app
COPY package.json ./
RUN npm install --omit=dev

COPY server.js ./
RUN addgroup -S playverse && adduser -S playverse -G playverse && mkdir -p /data && chown -R playverse:playverse /app /data

USER playverse
ENV NODE_ENV=production
ENV PORT=8443
EXPOSE 8443

CMD ["node", "server.js"]
