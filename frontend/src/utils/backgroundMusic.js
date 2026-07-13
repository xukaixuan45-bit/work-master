import { LocalNotifications } from '@capacitor/local-notifications';
import { Toast } from 'vant';
import { Capacitor } from '@capacitor/core';

// 请求通知权限
export async function requestNotificationPermission() {
  try {
    const result = await LocalNotifications.requestPermissions();
    return result.display === 'granted';
  } catch (error) {
    console.error('请求通知权限失败:', error);
    return false;
  }
}

// 检查通知权限
export async function checkNotificationPermission() {
  try {
    const result = await LocalNotifications.checkPermissions();
    return result.display === 'granted';
  } catch (error) {
    console.error('检查通知权限失败:', error);
    return false;
  }
}

// 设置定时音乐提醒
export async function scheduleMusicReminder(notificationId, title, body, triggerTime, soundFile = 'jiuhouwuyou.mp3') {
  try {
    console.log('开始设置音乐提醒:', { notificationId, title, body, triggerTime, soundFile });
    
    // 检查平台信息
    const platform = Capacitor.getPlatform();
    console.log('当前平台:', platform);
    
    // 确保有通知权限
    const hasPermission = await checkNotificationPermission();
    console.log('通知权限状态:', hasPermission);
    
    if (!hasPermission) {
      console.log('请求通知权限...');
      const granted = await requestNotificationPermission();
      console.log('通知权限请求结果:', granted);
      if (!granted) {
        Toast.fail('需要通知权限才能播放提醒音乐');
        return false;
      }
    }

    // 检查音频文件是否存在（通过尝试加载的方式）
    let audioExists = true;
    if (soundFile && soundFile !== 'jiuhouwuyou.mp3') {
      try {
        const audioTest = new Audio();
        const audioUrl = new URL(`@/music/${soundFile}`, import.meta.url).href;
        audioTest.src = audioUrl;
        
        // 等待音频加载测试完成
        await new Promise((resolve, reject) => {
          audioTest.oncanplaythrough = resolve;
          audioTest.onerror = () => reject(new Error('音频文件加载失败'));
          setTimeout(() => reject(new Error('音频加载超时')), 3000); // 3秒超时
        });
      } catch (audioError) {
        console.warn('音频文件测试失败:', audioError);
        audioExists = false;
      }
    }

    // 对于Android，使用资源名称而不是文件路径
    const isAndroid = Capacitor.getPlatform() === 'android';
    console.log('是否为Android平台:', isAndroid);
    
    // 处理中文文件名：提取文件名（不含扩展名）作为Android资源名
    let soundName;
    if (isAndroid) {
      // 从文件名中提取基础名称（不含扩展名）
      const fileNameWithoutExt = soundFile.replace(/\.[^/.]+$/, '');
      // 如果是中文文件名，使用拼音版本，否则使用原始名称
      soundName = fileNameWithoutExt.includes('酒后无忧') ? 'jiuhouwuyou' : fileNameWithoutExt;
      console.log('Android音频资源名称:', soundName);
    } else {
      soundName = audioExists ? soundFile : null;
      console.log('Web/iOS音频文件:', soundName);
    }

    // 确保通知ID在Java int范围内 (-2,147,483,648 到 2,147,483,647)
    const validNotificationId = Math.abs(notificationId) % 2147483647;

    // 构建通知配置
    const notificationConfig = {
      id: validNotificationId,
      title: title,
      body: body,
      schedule: { at: new Date(triggerTime) },
      sound: soundName, // 如果音频文件不存在或测试失败，这里会是null
      ongoing: true, // 持续通知
      autoCancel: false,
      extra: {
        type: 'music_reminder',
        soundFile: soundFile,
        soundAvailable: audioExists // 记录音频是否可用
      }
    };
    
    console.log('通知配置:', notificationConfig);
    
    // 调度本地通知
    await LocalNotifications.schedule({
      notifications: [notificationConfig]
    });

    console.log('音乐提醒已设置:', { notificationId: validNotificationId, title, triggerTime, soundName });
    return true;
  } catch (error) {
    console.error('设置音乐提醒失败:', error);
    // 提供更详细的错误信息
    let errorMessage = '设置音乐提醒失败';
    if (error.message) {
      if (error.message.includes('Permission')) {
        errorMessage = '需要通知权限才能设置音乐提醒';
      } else if (error.message.includes('not found')) {
        errorMessage = '音频文件未找到，请检查文件是否存在';
      } else if (error.message.includes('Network')) {
        errorMessage = '网络错误，请检查网络连接';
      } else {
        errorMessage = `设置音乐提醒失败: ${error.message}`;
      }
    }
    Toast.fail(errorMessage);
    return false;
  }
}

// 设置简单的本地通知（不带音频）
export async function scheduleSimpleNotification(notificationId, title, body, triggerTime) {
  try {
    console.log('设置简单通知:', { notificationId, title, body, triggerTime });
    
    // 确保有通知权限
    const hasPermission = await checkNotificationPermission();
    if (!hasPermission) {
      const granted = await requestNotificationPermission();
      if (!granted) {
        Toast.fail('需要通知权限才能设置提醒');
        return false;
      }
    }

    // 确保通知ID在Java int范围内
    const validNotificationId = Math.abs(notificationId) % 2147483647;

    // 调度简单的本地通知（不带音频）
    await LocalNotifications.schedule({
      notifications: [{
        id: validNotificationId,
        title: title,
        body: body,
        schedule: { at: new Date(triggerTime) },
        ongoing: true,
        autoCancel: false,
        extra: {
          type: 'simple_reminder'
        }
      }]
    });

    console.log('简单通知设置成功');
    return true;
  } catch (error) {
    console.error('设置简单通知失败:', error);
    Toast.fail('设置简单通知失败');
    return false;
  }
}

// 设置多个定时音乐提醒
export async function scheduleMultipleMusicReminders(reminders) {
  try {
    // 确保有通知权限
    const hasPermission = await checkNotificationPermission();
    if (!hasPermission) {
      const granted = await requestNotificationPermission();
      if (!granted) {
        Toast.fail('需要通知权限才能播放提醒音乐');
        return false;
      }
    }

    // 对于Android，使用资源名称而不是文件路径
    const isAndroid = Capacitor.getPlatform() === 'android';
    
    // 处理中文文件名映射
    const getAndroidSoundName = (soundFile) => {
      const fileNameWithoutExt = soundFile.replace(/\.[^/.]+$/, '');
      return fileNameWithoutExt.includes('酒后无忧') ? 'jiuhouwuyou' : fileNameWithoutExt;
    };

    // 构建通知数组
    const notifications = reminders.map((reminder, index) => ({
      id: Math.abs(reminder.id || Date.now() + index) % 2147483647, // 确保ID在有效范围内
      title: reminder.title,
      body: reminder.body,
      schedule: { at: new Date(reminder.triggerTime) },
      sound: isAndroid ? getAndroidSoundName(reminder.soundFile || 'jiuhouwuyou.mp3') : (reminder.soundFile || 'jiuhouwuyou.mp3'),
      ongoing: true,
      autoCancel: false,
      extra: {
        type: 'music_reminder',
        soundFile: reminder.soundFile || 'jiuhouwuyou.mp3'
      }
    }));

    // 调度所有通知
    await LocalNotifications.schedule({ notifications });

    console.log('多个音乐提醒已设置:', notifications.length);
    return true;
  } catch (error) {
    console.error('设置多个音乐提醒失败:', error);
    Toast.fail('设置多个音乐提醒失败');
    return false;
  }
}

// 取消特定ID的通知
export async function cancelMusicReminder(notificationId) {
  try {
    // 确保通知ID在Java int范围内
    const validNotificationId = Math.abs(notificationId) % 2147483647;
    await LocalNotifications.cancel({ notifications: [{ id: validNotificationId }] });
    console.log('音乐提醒已取消:', validNotificationId);
    return true;
  } catch (error) {
    console.error('取消音乐提醒失败:', error);
    return false;
  }
}

// 取消所有音乐提醒
export async function cancelAllMusicReminders() {
  try {
    await LocalNotifications.removeAllDeliveredNotifications();
    // 在Android上，removeAllPendingNotifications可能未实现，所以我们忽略这个错误
    try {
      await LocalNotifications.removeAllPendingNotifications();
    } catch (error) {
      console.warn('removeAllPendingNotifications在当前平台上未实现，跳过此操作:', error);
    }
    console.log('所有音乐提醒已取消');
    return true;
  } catch (error) {
    console.error('取消所有音乐提醒失败:', error);
    return false;
  }
}

// 获取所有待处理的通知
export async function getPendingMusicReminders() {
  try {
    const pending = await LocalNotifications.getPending();
    const musicReminders = pending.notifications.filter(notification => 
      notification.extra && notification.extra.type === 'music_reminder'
    );
    return musicReminders;
  } catch (error) {
    console.error('获取待处理音乐提醒失败:', error);
    return [];
  }
}