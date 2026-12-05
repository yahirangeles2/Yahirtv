# YahirTV Live TV

This update adds a live-channel section backed by Cloudflare Worker endpoints.

## Included channels

- DW Español
- RTVE 24 Horas
- RTVE La 2
- Canal Once México
- CGTN Español
- RTVE 24 Horas Catalunya
- Teledeporte RTVE

Canal 22 and France 24 Español are excluded until their official embedding authorization and regional availability are confirmed. The supplied FAST and third-party-hosted URLs are not included without direct broadcaster authorization. Public reachability does not establish redistribution rights.

## Endpoints

- `/v1/live/channels`
- `/v1/live/{channel-id}`

Deploy with `wrangler deploy`. Stream availability may change and should be checked regularly.
