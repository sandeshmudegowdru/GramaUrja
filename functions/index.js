/**
 * Optional Firebase Cloud Function (Node 18+) — emits FCM topic alerts when /powerStatus updates.
 *
 * Setup:
 *   npm install -g firebase-tools
 *   firebase init functions
 *   firebase deploy --only functions:notifyZonePowerChange
 *
 * Configure ANDROID_TOPIC_PREFIX if you change TopicIds.zoneTopic() on clients.
 */

const functions = require('firebase-functions/v1');
const admin = require('firebase-admin');

admin.initializeApp();

const ANDROID_TOPIC_PREFIX = 'zone_';

exports.notifyZonePowerChange = functions.database
    .ref('/powerStatus/{zoneId}')
    .onWrite(async (change, context) => {
      const after = change.after.val();
      if (!after || !after.status) {
        return null;
      }

      const zoneId = context.params.zoneId;
      const topic =
        ANDROID_TOPIC_PREFIX +
        zoneId
          .toLowerCase()
          .replace(/[^a-z0-9_-]/g, '_')
          .substring(0, 180);

      const status = String(after.status).toUpperCase();
      const title =
        status === 'ON'
          ? 'ವಿದ್ಯುತ್ ಆನ್ ಆಗಿದೆ'
          : status === 'OFF'
            ? 'ವಿದ್ಯುತ್ ಆಫ್ ಆಗಿದೆ'
            : 'Power update';

      const body =
        `${after.zoneName || zoneId} • ${after.updatedBy || 'Someone'} ಸ್ಟೇಟಸ್ ಬದಲಿಸಿದ್ದಾರೆ`;

      const message = {
        topic,
        notification: {
          title,
          body,
        },
        data: {
          zoneId,
          status,
        },
      };

      await admin.messaging().send(message);
      return null;
    });
