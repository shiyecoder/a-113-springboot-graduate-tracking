/**
 * 全局时间格式化工具函数
 * 统一处理系统中所有的时间格式
 */

/**
 * 格式化时间
 * @param {string|Date} time - 时间字符串或Date对象
 * @param {string} format - 格式化模式，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time, format = 'YYYY-MM-DD HH:mm:ss') {
    if (!time) return ''
    const date = new Date(time)
    if (isNaN(date.getTime())) return ''

    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')

    return format
        .replace('YYYY', year)
        .replace('MM', month)
        .replace('DD', day)
        .replace('HH', hours)
        .replace('mm', minutes)
        .replace('ss', seconds)
}

/**
 * 格式化为日期（不含时间）
 * @param {string|Date} time - 时间
 * @returns {string} YYYY-MM-DD格式
 */
export function formatDate(time) {
    return formatTime(time, 'YYYY-MM-DD')
}

/**
 * 格式化为相对时间（如：刚刚、5分钟前、1小时前）
 * @param {string|Date} time - 时间
 * @returns {string} 相对时间描述
 */
export function formatRelativeTime(time) {
    if (!time) return ''
    const now = new Date()
    const target = new Date(time)
    const diff = now - target
    const seconds = Math.floor(diff / 1000)
    const minutes = Math.floor(seconds / 60)
    const hours = Math.floor(minutes / 60)
    const days = Math.floor(hours / 24)

    if (seconds < 60) return '刚刚'
    if (minutes < 60) return `${minutes}分钟前`
    if (hours < 24) return `${hours}小时前`
    if (days < 30) return `${days}天前`
    return formatTime(time, 'YYYY-MM-DD')
}
